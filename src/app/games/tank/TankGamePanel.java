package app.games.tank;

import app.core.AssetLoader;
import app.core.SceneManager;
import app.dashboard.DashboardPanel;
import app.games.common.GamePanel;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

public class TankGamePanel extends GamePanel {
    public static final String SCENE_NAME = "TANK_GAME";
    private enum State { BRIEFING, SELECTION, PLAYING, EXPLODING, RESULT }
    private State state = State.BRIEFING;

    private BufferedImage bgBattle, bgGame;
    private Tank p1, p2;
    private List<Shape> walls = new ArrayList<>();
    private List<Shape> mines = new ArrayList<>(); // Tách riêng mìn để xử lý va chạm
    private List<PowerUp> powerUps = new ArrayList<>();
    private List<Particle> particles = new ArrayList<>();
    private Set<Integer> keys = new HashSet<>();
    private String winner = "";
    
    private Rectangle btnReady = new Rectangle(515, 540, 250, 60);
    private Rectangle btnEasy = new Rectangle(515, 300, 250, 70);
    private Rectangle btnMed = new Rectangle(515, 390, 250, 70);
    private Rectangle btnHard = new Rectangle(515, 480, 250, 70);
    private Rectangle btnExit = new Rectangle(20, 12, 210, 38);
    private boolean exitHovered = false;

    public TankGamePanel() {
        super(SCENE_NAME);
        bgBattle = AssetLoader.loadImage("app/assets/images/tank/bg_battle.png");
        bgGame = AssetLoader.loadImage("app/assets/images/tank/bg_game.png");
        setupInput();
    }

    private void exitToDashboard() {
        keys.clear();
        exitHovered = false;
        setCursor(Cursor.getDefaultCursor());
        state = State.BRIEFING;
        SceneManager.getInstance().switchScene(DashboardPanel.SCENE_NAME);
    }

    private void setupInput() {
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    exitToDashboard();
                    return;
                }
                keys.add(e.getKeyCode());
            }
            @Override public void keyReleased(KeyEvent e) { keys.remove(e.getKeyCode()); }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                Point p = e.getPoint();
                if (btnExit.contains(p)) {
                    exitToDashboard();
                    return;
                }
                if (state == State.BRIEFING && btnReady.contains(p)) state = State.SELECTION;
                else if (state == State.SELECTION) {
                    if (btnEasy.contains(p)) initMission(0.65);
                    else if (btnMed.contains(p)) initMission(0.38);
                    else if (btnHard.contains(p)) initMission(0.18);
                } else if (state == State.RESULT) state = State.BRIEFING;
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                boolean hovered = btnExit.contains(e.getPoint());
                if (hovered != exitHovered) {
                    exitHovered = hovered;
                    setCursor(hovered ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                    repaint();
                }
            }
        });
    }

    private void initMission(double bp) {
        walls.clear(); mines.clear(); powerUps.clear(); particles.clear();
        generateBattlefield(bp);
        p1 = new Tank(100, 110, 0, new Color(200, 40, 40));
        p2 = new Tank(1180, 610, Math.PI, new Color(40, 180, 40));
        state = State.PLAYING;
    }

    private void generateBattlefield(double bp) {
        int rows = 8, cols = 14, cw = 85, ch = 75, ox = 50, oy = 60;
        Random r = new Random();
        
        // SỬA LỖI HỤT KHUNG: Tính toán lại độ rộng viền chính xác
        int totalW = cols * cw;
        int totalH = rows * ch;
        walls.add(new Rectangle(ox, oy, totalW, 12)); // Trên
        walls.add(new Rectangle(ox, oy + totalH, totalW + 12, 12)); // Dưới
        walls.add(new Rectangle(ox, oy, 12, totalH)); // Trái
        walls.add(new Rectangle(ox + totalW, oy, 12, totalH)); // Phải (Cạnh hụt đã được fix)

        // Theo dõi các ô đã có đối tượng để tránh chồng lấn
        Set<String> occupied = new HashSet<>();

        for(int i=1; i<rows; i++) {
            for(int j=1; j<cols; j++) {
                if(r.nextDouble() > bp) {
                    if(r.nextBoolean()) walls.add(new Rectangle(ox+j*cw, oy+(i-1)*ch, 8, ch));
                    else walls.add(new Rectangle(ox+(j-1)*cw, oy+i*ch, cw, 8));
                    occupied.add(i + "-" + j);
                }
            }
        }

        // Đặt Mìn (Màu đen viền đỏ) - Đảm bảo không đè lên tường
        int count = 0;
        while(count < 8) {
            int rr = 1 + r.nextInt(rows - 1);
            int rc = 1 + r.nextInt(cols - 1);
            if(!occupied.contains(rr + "-" + rc)) {
                mines.add(new java.awt.geom.Ellipse2D.Double(ox + rc*cw + 30, oy + rr*ch + 25, 24, 24));
                occupied.add(rr + "-" + rc);
                count++;
            }
        }

        // Đặt 5 Vật phẩm - Chỗ khó tiếp cận
        count = 0;
        while(count < 5) {
            int rr = r.nextInt(rows);
            int rc = r.nextInt(cols);
            if(!occupied.contains(rr + "-" + rc)) {
                powerUps.add(PowerUpFactory.create(ox + rc*cw + 40, oy + rr*ch + 35));
                occupied.add(rr + "-" + rc);
                count++;
            }
        }
    }

    @Override
    public void onExit() {
        super.onExit();
        keys.clear();
    }

    @Override
    protected void updateGame() {
        if (state == State.PLAYING) {
            p1.move(keys.contains(KeyEvent.VK_W), keys.contains(KeyEvent.VK_S), keys.contains(KeyEvent.VK_A), keys.contains(KeyEvent.VK_D), walls);
            if (keys.contains(KeyEvent.VK_SPACE)) p1.shoot();
            
            p2.move(keys.contains(KeyEvent.VK_UP), keys.contains(KeyEvent.VK_DOWN), keys.contains(KeyEvent.VK_LEFT), keys.contains(KeyEvent.VK_RIGHT), walls);
            if (keys.contains(KeyEvent.VK_ENTER)) p2.shoot();

            p1.update(); p2.update();
            updateElements();
            checkCombat();
        } else if (state == State.EXPLODING) {
            particles.forEach(Particle::update);
            if (particles.stream().noneMatch(Particle::isActive)) state = State.RESULT;
        }
    }

    private void updateElements() {
        powerUps.forEach(PowerUp::update);
        powerUps.removeIf(pw -> {
            if(p1.getBounds().intersects(pw.getBounds())) { pw.apply(p1); return true; }
            if(p2.getBounds().intersects(pw.getBounds())) { pw.apply(p2); return true; }
            return !pw.isActive();
        });
        particles.forEach(Particle::update);
        particles.removeIf(p -> !p.isActive());
    }

    private void checkCombat() {
        // QUAN TRỌNG: ĐÂM VÀO MÌN PHẢI NỔ NGAY
        for(Shape m : mines) {
            if(CollisionManager.checkIntersection(p1.getBounds(), m)) { startExplosion(p1); winner = "GREEN FORCE VICTORIOUS"; break; }
            if(CollisionManager.checkIntersection(p2.getBounds(), m)) { startExplosion(p2); winner = "RED FORCE VICTORIOUS"; break; }
        }

        List<Bullet> all = new ArrayList<>(p1.getBullets());
        all.addAll(p2.getBullets());
        for(Bullet b : all) {
            if(!b.isActive()) continue;
            b.checkWallCollision(walls);
            if(b.getBounds().intersects(p1.getBounds())) {
                if(!p1.isShielded()) { startExplosion(p1); winner = "GREEN UNIT ELIMINATED RED"; }
                b.setActive(false);
            }
            if(b.getBounds().intersects(p2.getBounds())) {
                if(!p2.isShielded()) { startExplosion(p2); winner = "RED UNIT ELIMINATED GREEN"; }
                b.setActive(false);
            }
        }
    }

    private void startExplosion(Tank t) {
        t.die();
        // Hiệu ứng nổ lửa và khói (120 hạt)
        for(int i=0; i<120; i++) particles.add(new Particle(t.getX(), t.getY()));
        state = State.EXPLODING;
    }

    @Override
    protected void renderGame(Graphics2D g) {
        BufferedImage currentBg = (state == State.PLAYING || state == State.EXPLODING) ? bgGame : bgBattle;
        if (currentBg != null) g.drawImage(currentBg, 0, 0, 1280, 720, null);

        if (state == State.PLAYING || state == State.EXPLODING) {
            g.setColor(new Color(250, 250, 250, 180)); g.fillRect(50, 60, 1190, 610);
            for(Shape s : walls) { g.setColor(new Color(40,40,40)); g.fill(s); }
            for(Shape m : mines) { // Vẽ mìn
                g.setColor(Color.BLACK); g.fill(m);
                g.setColor(Color.RED); g.setStroke(new BasicStroke(2)); g.draw(m);
            }
            powerUps.forEach(pw -> pw.render(g));
            p1.render(g); p2.render(g);
            particles.forEach(p -> p.draw(g));
        } else drawUI(g);

        drawExitButton(g);
    }

    private void drawExitButton(Graphics2D g) {
        g.setColor(exitHovered ? new Color(192, 57, 43) : new Color(30, 36, 48, 220));
        g.fillRoundRect(btnExit.x, btnExit.y, btnExit.width, btnExit.height, 14, 14);
        g.setColor(exitHovered ? Color.WHITE : new Color(230, 126, 34));
        g.setStroke(new BasicStroke(2f));
        g.drawRoundRect(btnExit.x, btnExit.y, btnExit.width, btnExit.height, 14, 14);

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        FontMetrics fm = g.getFontMetrics();
        String label = "← Dashboard (ESC)";
        int tx = btnExit.x + (btnExit.width - fm.stringWidth(label)) / 2;
        int ty = btnExit.y + (btnExit.height + fm.getAscent()) / 2 - 2;
        g.drawString(label, tx, ty);
    }

    private void drawUI(Graphics2D g) {
        g.setColor(new Color(255, 255, 255, 210));
        g.fillRoundRect(290, 60, 700, 600, 40, 40);
        g.setColor(new Color(230, 126, 34)); g.setStroke(new BasicStroke(6));
        g.drawRoundRect(290, 60, 700, 600, 40, 40);
        
        g.setColor(Color.BLACK);
        if(state == State.BRIEFING) {
            drawCentered(g, "TACTICAL COMMAND BRIEFING", 130, new Font("Stencil", Font.BOLD, 42));
            g.setFont(new Font("Arial", Font.BOLD, 17));
            int y = 200;
            g.drawString("• CONTROLS P1: WASD keys to move, SPACE to fire burst.", 330, y);
            g.drawString("• CONTROLS P2: ARROW keys to move, ENTER to fire burst.", 330, y+35);
            g.drawString("• BALLISTICS: Bullets bounce off walls (10s lifespan).", 330, y+70);
            
            new SpeedPowerUp(360, y+130).render(g);
            g.setColor(Color.BLACK); g.drawString("LIGHTNING: 2x Speed (10 seconds).", 405, y+135);
            new ShieldPowerUp(360, y+180).render(g);
            g.setColor(Color.BLACK); g.drawString("GUARDIAN SHIELD: Absorb one lethal hit (10s).", 405, y+185);
            
            g.setColor(Color.BLACK); g.fillOval(350, y+230, 20, 20); g.setColor(Color.RED); g.drawOval(350, y+230, 20, 20);
            g.setColor(new Color(200, 0, 0)); g.drawString("MINES: Deadly obstacles. Touch = Instant Explosion.", 405, y+245);
            
            g.setColor(new Color(192, 57, 43)); g.fill(btnReady);
            g.setColor(Color.WHITE); drawCentered(g, "ACCEPT MISSION", 580, new Font("Arial", Font.BOLD, 22));
        } else if(state == State.SELECTION) {
            drawCentered(g, "SELECT OPERATION LEVEL", 180, new Font("Stencil", Font.BOLD, 40));
            drawBtn(g, btnEasy, "RECRUIT", new Color(39, 174, 96));
            drawBtn(g, btnMed, "VETERAN", new Color(241, 196, 15));
            drawBtn(g, btnHard, "ELITE", new Color(192, 57, 43));
        } else {
            drawCentered(g, "MISSION REPORT", 200, new Font("Stencil", Font.BOLD, 55));
            g.setColor(new Color(192, 57, 43)); drawCentered(g, winner, 350, new Font("Arial", Font.BOLD, 40));
            g.setColor(new Color(50, 50, 50)); drawCentered(g, "CLICK TO RE-ASSIGN COMMAND", 500, new Font("Arial", Font.ITALIC, 22));
        }
    }

    private void drawCentered(Graphics2D g, String t, int y, Font f) {
        g.setFont(f); FontMetrics fm = g.getFontMetrics();
        g.drawString(t, (1280 - fm.stringWidth(t)) / 2, y);
    }

    private void drawBtn(Graphics2D g, Rectangle r, String t, Color c) {
        g.setColor(c); g.fillRoundRect(r.x, r.y, r.width, r.height, 20, 20);
        g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.BOLD, 20));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(t, r.x + (r.width - fm.stringWidth(t)) / 2, r.y + (r.height/2) + (fm.getAscent()/2) - 5);
    }
}