package app.games.shooter;

import app.core.SceneManager;
import app.games.common.GamePanel;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ShootingMiniGame extends GamePanel {
    public static final String SCENE_NAME = "SHOOTER_MINIGAME_INSTANCE";

    private final MiniGameListener listener;
    private final Difficulty difficulty;

    private final Camera camera;
    private final List<Target> targets = new ArrayList<>();

    private int score = 0;
    private double timeRemaining;

    private Robot robot;
    private final int crosshairX;
    private final int crosshairY;

    private final int worldWidth = 3000;
    private final int worldHeight = 2000;

    private boolean isRobotMoving = false;
    private long lastTime;

    private final WeaponInventory inventory = new WeaponInventory();
    private final TargetFactory targetFactory = new TargetFactory();
    private final ShootingResultOverlay resultOverlay = new ShootingResultOverlay();

    private boolean isGameOver = false;

    public ShootingMiniGame(MiniGameListener listener, Difficulty difficulty) {
        super(SCENE_NAME);
        this.listener = listener;
        this.difficulty = difficulty;
        this.timeRemaining = difficulty.getTimeLimitSeconds();

        // Cố định crosshair ở chính giữa panel
        this.crosshairX = getPreferredSize().width / 2;
        this.crosshairY = getPreferredSize().height / 2;

        this.camera = new Camera(getPreferredSize().width, getPreferredSize().height, worldWidth, worldHeight);

        // Khởi tạo kho vũ khí đa hình (Polymorphism & OCP)
        inventory.addWeapon(Weapon.createDefaultAK47());
        inventory.addWeapon(Weapon.createDefaultPistol());

        initTargets();
        initInput();
    }

    private void initTargets() {
        int minX = crosshairX;
        int maxX = worldWidth - crosshairX;
        int minY = crosshairY;
        int maxY = worldHeight - crosshairY;

        for (int i = 0; i < difficulty.getTargetCount(); i++) {
            targets.add(targetFactory.createTarget(difficulty, minX, maxX, minY, maxY));
        }
    }

    private void initInput() {
        try {
            robot = new Robot();
        } catch (AWTException e) {
            System.err.println("Warning: Cannot initialize Robot. " + e.getMessage());
        }

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                handleMouse(e.getX(), e.getY());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                handleMouse(e.getX(), e.getY());
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (isGameOver) {
                    if (resultOverlay.isReturnButtonClicked(e.getPoint())) {
                        finishGame();
                    }
                } else if (SwingUtilities.isLeftMouseButton(e)) {
                    shoot();
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (isGameOver) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE
                            || e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        finishGame();
                    }
                } else {
                    if (e.getKeyCode() == KeyEvent.VK_Q) {
                        inventory.nextWeapon();
                    } else if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                        shoot();
                    } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        finishGame();
                    }
                }
            }
        });
    }

    private void handleMouse(int ex, int ey) {
        if (isGameOver || isRobotMoving)
            return;

        int dx = ex - crosshairX;
        int dy = ey - crosshairY;

        if (dx != 0 || dy != 0) {
            // Giảm tốc độ di chuyển tâm (thực chất là camera) đi 50%
            camera.move(dx * 0.5, dy * 0.5);

            if (robot != null && isShowing()) {
                Point p = getLocationOnScreen();
                int absCenterX = p.x + crosshairX;
                int absCenterY = p.y + crosshairY;

                isRobotMoving = true;
                robot.mouseMove(absCenterX, absCenterY);

                SwingUtilities.invokeLater(() -> isRobotMoving = false);
            }
        }
    }

    private void shoot() {
        Weapon currentWeapon = inventory.getCurrentWeapon();
        if (currentWeapon == null || !currentWeapon.canShoot()) {
            return;
        }

        boolean fired = currentWeapon.triggerFire();
        if (!fired) {
            return;
        }

        // Tách biệt ranh giới Model-View: chuyển Screen crosshair sang World coordinates
        double worldClickX = camera.toWorldX(crosshairX);
        double worldClickY = camera.toWorldY(crosshairY);

        boolean hitAny = false;
        for (Target target : targets) {
            if (target.contains(worldClickX, worldClickY)) {
                hitAny = true;
                boolean wasKilled = target.takeDamage(currentWeapon.getDamage());
                if (wasKilled) {
                    score += target.getScore();
                }
                break; // Chỉ bắn trúng 1 mục tiêu mỗi lần click
            }
        }

        // Bắn trượt: Trừ 5 điểm (tối thiểu 0 điểm)
        if (!hitAny) {
            score = Math.max(0, score - 5);
        }
    }

    @Override
    public void onEnter() {
        super.onEnter();
        // Ẩn chuột
        BufferedImage cursorImg = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Cursor blankCursor = Toolkit.getDefaultToolkit().createCustomCursor(cursorImg, new Point(0, 0), "blank cursor");
        setCursor(blankCursor);
        lastTime = System.nanoTime();
    }

    @Override
    public void onExit() {
        super.onExit();
        setCursor(Cursor.getDefaultCursor());
    }

    @Override
    protected void updateGame() {
        if (isGameOver) {
            return;
        }

        long now = System.nanoTime();
        double dt = (now - lastTime) / 1_000_000_000.0;
        lastTime = now;

        timeRemaining -= dt;

        inventory.update(dt);

        boolean allHit = true;
        for (Target t : targets) {
            t.update(dt);
            if (!t.isHit()) {
                allHit = false;
            }
        }

        if (timeRemaining <= 0 || allHit || inventory.isAllOutOfAmmo()) {
            triggerGameOver();
        }
    }

    private void triggerGameOver() {
        if (isGameOver)
            return;
        isGameOver = true;
        setCursor(Cursor.getDefaultCursor());
    }

    private void finishGame() {
        if (listener != null) {
            listener.onGameFinished(new Reward("Huy hiệu xạ thủ - [" + difficulty.name() + "]", score));
        }
    }

    @Override
    protected void renderGame(Graphics2D g) {
        // Nền rừng
        Image bgImg = ShooterAssetManager.getImage("jungle_bg.png");
        if (bgImg != null) {
            g.drawImage(bgImg, -camera.getOffsetX(), -camera.getOffsetY(), worldWidth, worldHeight, null);
        } else {
            g.setColor(new Color(50, 70, 50));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(new Color(40, 60, 40));
            int offsetX = camera.getOffsetX();
            int offsetY = camera.getOffsetY();
            for (int i = 0; i <= worldWidth; i += 100) {
                g.drawLine(i - offsetX, -offsetY, i - offsetX, worldHeight - offsetY);
            }
            for (int i = 0; i <= worldHeight; i += 100) {
                g.drawLine(-offsetX, i - offsetY, worldWidth - offsetX, i - offsetY);
            }
        }

        // Vẽ mục tiêu
        for (Target t : targets) {
            t.render(g, camera);
        }

        // Vẽ vũ khí đang cầm (Súng)
        Weapon currentWeapon = inventory.getCurrentWeapon();
        if (currentWeapon != null) {
            currentWeapon.render(g, getWidth(), getHeight());
        }

        // Vẽ tâm ngắm cố định
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawLine(crosshairX - 10, crosshairY, crosshairX + 10, crosshairY);
        g.drawLine(crosshairX, crosshairY - 10, crosshairX, crosshairY + 10);
        g.setColor(Color.BLACK);
        g.drawRect(crosshairX - 1, crosshairY - 1, 2, 2);

        // Vẽ UI góc trên bên trái
        g.setColor(Color.YELLOW);
        g.setFont(new Font("SansSerif", Font.BOLD, 24));
        g.drawString("Điểm: " + score, 20, 40);
        g.drawString(String.format("Thời gian: %.1f", Math.max(0, timeRemaining)), 20, 70);

        // HUD vũ khí & số đạn ở góc dưới màn hình, bên cạnh khẩu súng
        renderWeaponHUD(g);

        if (isGameOver) {
            resultOverlay.render(g, getWidth(), getHeight(), score, difficulty, timeRemaining, targets, inventory);
        }
    }

    private void renderWeaponHUD(Graphics2D g) {
        Weapon currentWeapon = inventory.getCurrentWeapon();
        if (currentWeapon == null) {
            return;
        }

        int boxW = 220;
        int boxH = 68;
        int boxX = getWidth() - 480;
        int boxY = getHeight() - 85;

        // Khung nền HUD tối mờ
        g.setColor(new Color(24, 32, 44, 220));
        g.fillRoundRect(boxX, boxY, boxW, boxH, 14, 14);

        // Viền vàng kim loại
        g.setColor(new Color(241, 196, 15, 200));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(boxX, boxY, boxW, boxH, 14, 14);

        // Dòng trên: Tên súng & Hướng dẫn [Q]
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        g.setColor(new Color(236, 240, 241));
        g.drawString("🔫 " + currentWeapon.getName(), boxX + 12, boxY + 24);

        g.setFont(new Font("SansSerif", Font.BOLD, 12));
        g.setColor(new Color(241, 196, 15));
        g.drawString("[Q] Đổi súng", boxX + boxW - 85, boxY + 24);

        // Dòng dưới: Số đạn to rõ nét & Sát thương
        Color ammoColor = currentWeapon.getCurrentAmmo() > 3 ? new Color(46, 204, 113) : new Color(231, 76, 60);
        g.setColor(ammoColor);
        g.setFont(new Font("SansSerif", Font.BOLD, 26));
        String ammoText = currentWeapon.getCurrentAmmo() + " / " + currentWeapon.getMaxAmmo();
        g.drawString(ammoText, boxX + 12, boxY + 56);

        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g.setColor(new Color(189, 195, 199));
        g.drawString("• " + currentWeapon.getDamage() + " DMG", boxX + 130, boxY + 54);
    }
}
