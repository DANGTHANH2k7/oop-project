package app.dashboard;

import app.core.AssetLoader;
import app.core.Scene;
import app.core.SceneManager;
import app.games.shooter.ShooterGamePanel;
import app.games.tank.TankGamePanel;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class DashboardPanel extends JPanel implements Scene {
    public static final String SCENE_NAME = "DASHBOARD";

    /**
     * Enum quản lý 4 góc nhìn panorama bảo tàng 360° (0°, 90°, 180°, 270°)
     */
    public enum ViewDirection {
        TANK_VIEW("Gian Xe Tăng 843 (Góc 0°)", "assets/images/dashboard/1.png", "GÓC NHÌN: 0° (CHÍNH DIỆN)"),
        EXHIBIT_90_VIEW("Khu Trưng Bày Lịch Sử (Góc 90°)", "assets/images/dashboard/4.png", "GÓC NHÌN: 90° (BÊN PHẢI)"),
        EXHIBIT_180_VIEW("Gian Kỷ Vật & Vũ Khí (Góc 180°)", "assets/images/dashboard/2.png", "GÓC NHÌN: 180° (ĐỐI DIỆN)"),
        EXHIBIT_270_VIEW("Khu Trận Địa Khí Tài (Góc 270°)", "assets/images/dashboard/3.png", "GÓC NHÌN: 270° (BÊN TRÁI)");

        private final String title;
        private final String imagePath;
        private final String viewTag;

        ViewDirection(String title, String imagePath, String viewTag) {
            this.title = title;
            this.imagePath = imagePath;
            this.viewTag = viewTag;
        }

        public String getTitle() { return title; }
        public String getImagePath() { return imagePath; }
        public String getViewTag() { return viewTag; }

        public ViewDirection next() {
            ViewDirection[] vals = values();
            return vals[(this.ordinal() + 1) % vals.length];
        }

        public ViewDirection previous() {
            ViewDirection[] vals = values();
            return vals[(this.ordinal() - 1 + vals.length) % vals.length];
        }
    }

    private ViewDirection currentDirection = ViewDirection.TANK_VIEW;

    // Cache 4 hình ảnh nền
    private BufferedImage bgTankView;
    private BufferedImage bgExhibit90View;
    private BufferedImage bgExhibit180View;
    private BufferedImage bgExhibit270View;

    private final Map<ViewDirection, List<InteractiveItem>> itemsByView = new EnumMap<>(ViewDirection.class);

    private InteractiveItem tankItem;
    private InteractiveItem docsButtonItem;
    private InteractiveItem gameButtonItem;

    private InteractiveItem cabinetItem;
    private InteractiveItem weaponDocsButtonItem;
    private InteractiveItem weaponGameButtonItem;

    // Các nút điều khiển độc lập trên Dashboard
    private InteractiveItem turnButtonItem;
    private InteractiveItem quizGameButtonItem;

    public DashboardPanel() {
        setPreferredSize(new Dimension(1280, 720));
        setBackground(new Color(20, 24, 33));
        setFocusable(true);

        initInteractiveItems();
        preloadImages();
        setupListeners();
    }

    private void initInteractiveItems() {
        // 1. Nút xoay 360° (Xoay 90° mỗi lần bấm)
        turnButtonItem = new InteractiveItem(
                "btn_turn",
                "🔄 Xoay Góc Nhìn",
                "Chuyển sang góc nhìn tiếp theo theo chiều kim đồng hồ",
                new Rectangle(510, 640, 260, 48),
                this::rotateNext);

        // 2. Nút Thử Thách Quiz
        quizGameButtonItem = new InteractiveItem(
                "btn_quiz_dashboard",
                "Trắc Nghiệm Lịch Sử",
                "Chuyển sang Minigame Quiz Trắc Nghiệm Kiến Thức",
                new Rectangle(1020, 640, 220, 48),
                () -> SceneManager.getInstance().switchScene(QuizGamePanel.SCENE_NAME));

        // ================= GIAN XE TĂNG 843 (GÓC 0°) =================
        List<InteractiveItem> tankItems = new ArrayList<>();

        tankItem = new InteractiveItem(
                "tank_843",
                "Xe Tăng T-54B (843)",
                "Tiến vào Dinh Độc Lập 1975",
                new Rectangle(540, 200, 420, 350),
                this::openTankDocs);

        docsButtonItem = new InteractiveItem(
                "btn_tank_docs",
                "📖 Xem Chi Tiết (Docs)",
                "Mở hồ sơ lịch sử và thông số kỹ thuật xe tăng",
                new Rectangle(760, 275, 190, 36),
                this::openTankDocs);

        gameButtonItem = new InteractiveItem(
                "btn_tank_game",
                "🎮 Vào Trận Địa Xe Tăng",
                "Chuyển sang Minigame Xe Tăng",
                new Rectangle(760, 320, 190, 36),
                () -> SceneManager.getInstance().switchScene("TANK_GAME"));

        tankItems.add(docsButtonItem);
        tankItems.add(gameButtonItem);
        tankItems.add(tankItem);
        itemsByView.put(ViewDirection.TANK_VIEW, tankItems);

        // ================= GÓC 90° (EXHIBIT_90_VIEW) =================
        List<InteractiveItem> exhibit90Items = new ArrayList<>();
        itemsByView.put(ViewDirection.EXHIBIT_90_VIEW, exhibit90Items);

        // ================= GIAN KỶ VẬT & VŨ KHÍ (GÓC 180°) =================
        List<InteractiveItem> exhibit180Items = new ArrayList<>();

        cabinetItem = new InteractiveItem(
                "cabinet_exhibit",
                "Vũ Khí & Khí Tài Chiến Đấu",
                "Gian trưng bày súng, lựu đạn & máy vô tuyến",
                new Rectangle(350, 220, 580, 400),
                this::openWeaponDocs);

        weaponDocsButtonItem = new InteractiveItem(
                "btn_weapon_docs",
                "📖 Xem Hồ Sơ Vũ Khí (Docs)",
                "Xem ma trận thông số mũ, súng AK, B-41, lựu đạn...",
                new Rectangle(540, 310, 200, 36),
                this::openWeaponDocs);

        weaponGameButtonItem = new InteractiveItem(
                "btn_weapon_game",
                "🎯 Vào Trường Bắn Pháo",
                "Chuyển sang Minigame Bắn Súng",
                new Rectangle(540, 355, 200, 36),
                () -> SceneManager.getInstance().switchScene("SHOOTER_GAME"));

        exhibit180Items.add(weaponDocsButtonItem);
        exhibit180Items.add(weaponGameButtonItem);
        exhibit180Items.add(cabinetItem);
        itemsByView.put(ViewDirection.EXHIBIT_180_VIEW, exhibit180Items);

        // ================= GÓC 270° (EXHIBIT_270_VIEW) =================
        List<InteractiveItem> exhibit270Items = new ArrayList<>();
        itemsByView.put(ViewDirection.EXHIBIT_270_VIEW, exhibit270Items);
    }

    private void preloadImages() {
        bgTankView = AssetLoader.loadImage(ViewDirection.TANK_VIEW.getImagePath());
        bgExhibit90View = AssetLoader.loadImage(ViewDirection.EXHIBIT_90_VIEW.getImagePath());
        bgExhibit180View = AssetLoader.loadImage(ViewDirection.EXHIBIT_180_VIEW.getImagePath());
        bgExhibit270View = AssetLoader.loadImage(ViewDirection.EXHIBIT_270_VIEW.getImagePath());
    }

    private void setupListeners() {
        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                handleMouseMove(e.getX(), e.getY());
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);

        // Bắt phím phím Mũi tên và Space để xoay góc
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_SPACE) {
                    rotateNext();
                } else if (e.getKeyCode() == KeyEvent.VK_LEFT) {
                    rotatePrevious();
                }
            }
        });
    }

    private void handleMouseMove(int mx, int my) {
        boolean cursorHand = false;

        // 1. Kiểm tra các nút chính
        turnButtonItem.setHovered(turnButtonItem.contains(mx, my));
        quizGameButtonItem.setHovered(quizGameButtonItem.contains(mx, my));

        if (turnButtonItem.isHovered() || quizGameButtonItem.isHovered()) {
            cursorHand = true;
        }

        // 2. Duyệt qua các item hiện vật của góc hiện tại
        List<InteractiveItem> currentItems = itemsByView.get(currentDirection);
        if (currentItems != null) {
            for (InteractiveItem item : currentItems) {
                boolean inside = item.contains(mx, my);
                item.setHovered(inside);
                if (inside) {
                    cursorHand = true;
                }
            }
        }

        if (currentDirection == ViewDirection.TANK_VIEW) {
            boolean anyTankChildHovered = docsButtonItem.isHovered() || gameButtonItem.isHovered();
            if (anyTankChildHovered) {
                tankItem.setHovered(true);
            }
        } else if (currentDirection == ViewDirection.EXHIBIT_180_VIEW) {
            boolean anyCabinetChildHovered = weaponDocsButtonItem.isHovered() || weaponGameButtonItem.isHovered();
            if (anyCabinetChildHovered) {
                cabinetItem.setHovered(true);
            }
        }

        setCursor(cursorHand ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        repaint();
    }

    private void handleMouseClick(int mx, int my) {
        if (turnButtonItem.contains(mx, my)) {
            turnButtonItem.triggerClick();
            return;
        }
        if (quizGameButtonItem.contains(mx, my)) {
            quizGameButtonItem.triggerClick();
            return;
        }

        List<InteractiveItem> currentItems = itemsByView.get(currentDirection);
        if (currentItems != null) {
            for (InteractiveItem item : currentItems) {
                if (item.contains(mx, my)) {
                    item.triggerClick();
                    return;
                }
            }
        }
    }

    /**
     * Xoay sang góc kế tiếp (+90 độ)
     */
    public void rotateNext() {
        currentDirection = currentDirection.next();
        resetAllHovers();
        setCursor(Cursor.getDefaultCursor());
        repaint();
    }

    /**
     * Xoay lại góc trước đó (-90 độ)
     */
    public void rotatePrevious() {
        currentDirection = currentDirection.previous();
        resetAllHovers();
        setCursor(Cursor.getDefaultCursor());
        repaint();
    }

    private void resetAllHovers() {
        turnButtonItem.setHovered(false);
        quizGameButtonItem.setHovered(false);
        for (List<InteractiveItem> items : itemsByView.values()) {
            for (InteractiveItem item : items) {
                item.setHovered(false);
            }
        }
    }

    private void openTankDocs() {
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        TankDocsDialog dialog = new TankDocsDialog(parentFrame);
        dialog.setVisible(true);
    }

    private void openWeaponDocs() {
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        WeaponDocsDialog dialog = new WeaponDocsDialog(parentFrame);
        dialog.setVisible(true);
    }

    @Override
    public String getSceneName() { return SCENE_NAME; }

    @Override
    public JPanel getPanel() { return this; }

    @Override
    public void onEnter() {
        requestFocusInWindow();
        repaint();
    }

    @Override
    public void onExit() { resetAllHovers(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth();
        int h = getHeight();

        // Lấy đúng ảnh tương ứng với 4 góc
        BufferedImage currentBg = switch (currentDirection) {
            case TANK_VIEW -> bgTankView;
            case EXHIBIT_90_VIEW -> bgExhibit90View;
            case EXHIBIT_180_VIEW -> bgExhibit180View;
            case EXHIBIT_270_VIEW -> bgExhibit270View;
        };

        if (currentBg != null) {
            g2d.drawImage(currentBg, 0, 0, w, h, null);
        } else {
            g2d.setColor(new Color(25, 28, 35));
            g2d.fillRect(0, 0, w, h);
        }

        drawOverlayBars(g2d, w, h);

        if (currentDirection == ViewDirection.TANK_VIEW) {
            drawTankInteractions(g2d);
        } else if (currentDirection == ViewDirection.EXHIBIT_180_VIEW) {
            drawExhibitInteractions(g2d);
        }

        drawHeader(g2d, w);
        drawTurnButton(g2d);
        drawQuizDashboardButton(g2d);
    }

    private void drawOverlayBars(Graphics2D g2d, int w, int h) {
        g2d.setColor(new Color(0, 0, 0, 160));
        g2d.fillRect(0, 0, w, 75);

        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(0, h - 85, w, 85);
    }

    private void drawHeader(Graphics2D g2d, int w) {
        g2d.setColor(new Color(229, 169, 60));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString("🏛 BẢO TÀNG LỊCH SỬ QUÂN SỰ VIỆT NAM — PHÒNG TRƯNG BÀY ẢO 360°", 28, 26);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2d.drawString(currentDirection.getTitle(), 28, 52);

        String viewTag = currentDirection.getViewTag();
        g2d.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2d.setColor(new Color(180, 200, 220));
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(viewTag, w - fm.stringWidth(viewTag) - 28, 42);
    }

    private void drawTurnButton(Graphics2D g2d) {
        Rectangle bounds = turnButtonItem.getBounds();
        boolean hovered = turnButtonItem.isHovered();

        Color btnBg = hovered ? new Color(229, 169, 60) : new Color(35, 42, 54, 230);
        Color btnBorder = hovered ? Color.WHITE : new Color(229, 169, 60, 200);
        Color textColor = hovered ? Color.BLACK : Color.WHITE;

        g2d.setColor(btnBg);
        g2d.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 24, 24);
        g2d.setColor(btnBorder);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 24, 24);

        g2d.setColor(textColor);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 15));
        String text = turnButtonItem.getName();
        FontMetrics fm = g2d.getFontMetrics();
        int tx = bounds.x + (bounds.width - fm.stringWidth(text)) / 2;
        int ty = bounds.y + (bounds.height + fm.getAscent() - fm.getDescent()) / 2;
        g2d.drawString(text, tx, ty);

        g2d.setColor(new Color(170, 185, 205));
        g2d.setFont(new Font("SansSerif", Font.ITALIC, 13));
        g2d.drawString("💡 Phím tắt: [→ / Space] xoay phải, [←] xoay trái", 30, 668);
    }

    private void drawQuizDashboardButton(Graphics2D g2d) {
        Rectangle bounds = quizGameButtonItem.getBounds();
        boolean hovered = quizGameButtonItem.isHovered();

        Color btnBg = hovered ? new Color(230, 126, 34) : new Color(45, 52, 65, 230);
        Color btnBorder = hovered ? Color.WHITE : new Color(230, 126, 34, 200);
        Color textColor = Color.WHITE;

        g2d.setColor(btnBg);
        g2d.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 24, 24);
        g2d.setColor(btnBorder);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 24, 24);

        g2d.setColor(textColor);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        String text = quizGameButtonItem.getName();
        FontMetrics fm = g2d.getFontMetrics();
        int tx = bounds.x + (bounds.width - fm.stringWidth(text)) / 2;
        int ty = bounds.y + (bounds.height + fm.getAscent() - fm.getDescent()) / 2;
        g2d.drawString(text, tx, ty);
    }

    private void drawTankInteractions(Graphics2D g2d) {
        Rectangle tankBounds = tankItem.getBounds();

        if (!tankItem.isHovered()) {
            int beaconX = 720;
            int beaconY = 360;
            g2d.setColor(new Color(229, 169, 60, 200));
            g2d.fillOval(beaconX - 10, beaconY - 10, 20, 20);
            g2d.setColor(Color.WHITE);
            g2d.fillOval(beaconX - 4, beaconY - 4, 8, 8);

            g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2d.setColor(Color.WHITE);
            g2d.drawString("🔍 Rê chuột vào Xe Tăng 843", beaconX + 18, beaconY + 5);
            return;
        }

        g2d.setColor(new Color(229, 169, 60, 150));
        g2d.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[] { 8, 6 }, 0));
        g2d.drawRoundRect(tankBounds.x, tankBounds.y, tankBounds.width, tankBounds.height, 16, 16);

        int cardX = 740;
        int cardY = 190;
        int cardW = 230;
        int cardH = 185;

        g2d.setColor(new Color(20, 24, 33, 235));
        g2d.fillRoundRect(cardX, cardY, cardW, cardH, 14, 14);
        g2d.setColor(new Color(229, 169, 60));
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(cardX, cardY, cardW, cardH, 14, 14);

        g2d.setColor(new Color(229, 169, 60));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2d.drawString("★ BẢO VẬT QUỐC GIA", cardX + 16, cardY + 28);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2d.drawString(tankItem.getName(), cardX + 16, cardY + 50);

        g2d.setColor(new Color(175, 185, 200));
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.drawString(tankItem.getDescription(), cardX + 16, cardY + 68);

        Rectangle docsBounds = docsButtonItem.getBounds();
        boolean docsHover = docsButtonItem.isHovered();
        g2d.setColor(docsHover ? new Color(229, 169, 60) : new Color(45, 52, 65));
        g2d.fillRoundRect(docsBounds.x, docsBounds.y, docsBounds.width, docsBounds.height, 8, 8);
        g2d.setColor(docsHover ? Color.WHITE : new Color(229, 169, 60));
        g2d.setStroke(new BasicStroke(1.2f));
        g2d.drawRoundRect(docsBounds.x, docsBounds.y, docsBounds.width, docsBounds.height, 8, 8);

        g2d.setColor(docsHover ? Color.BLACK : Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString(docsButtonItem.getName(), docsBounds.x + 18, docsBounds.y + 23);

        Rectangle gameBounds = gameButtonItem.getBounds();
        boolean gameHover = gameButtonItem.isHovered();
        g2d.setColor(gameHover ? new Color(46, 160, 67) : new Color(34, 75, 48));
        g2d.fillRoundRect(gameBounds.x, gameBounds.y, gameBounds.width, gameBounds.height, 8, 8);
        g2d.setColor(gameHover ? Color.WHITE : new Color(63, 185, 80));
        g2d.drawRoundRect(gameBounds.x, gameBounds.y, gameBounds.width, gameBounds.height, 8, 8);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString(gameButtonItem.getName(), gameBounds.x + 16, gameBounds.y + 23);
    }

    private void drawExhibitInteractions(Graphics2D g2d) {
        Rectangle cabBounds = cabinetItem.getBounds();

        if (!cabinetItem.isHovered()) {
            int pinX = 640;
            int pinY = 400;
            g2d.setColor(new Color(66, 153, 225, 200));
            g2d.fillOval(pinX - 10, pinY - 10, 20, 20);
            g2d.setColor(Color.WHITE);
            g2d.fillOval(pinX - 4, pinY - 4, 8, 8);

            g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2d.setColor(Color.WHITE);
            g2d.drawString("🎯 " + cabinetItem.getDescription(), pinX + 18, pinY + 5);
            return;
        }

        g2d.setColor(new Color(66, 153, 225, 150));
        g2d.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[] { 8, 6 }, 0));
        g2d.drawRoundRect(cabBounds.x, cabBounds.y, cabBounds.width, cabBounds.height, 16, 16);

        int cardX = 520;
        int cardY = 220;
        int cardW = 240;
        int cardH = 185;

        g2d.setColor(new Color(20, 24, 33, 235));
        g2d.fillRoundRect(cardX, cardY, cardW, cardH, 14, 14);
        g2d.setColor(new Color(66, 153, 225));
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(cardX, cardY, cardW, cardH, 14, 14);

        g2d.setColor(new Color(66, 153, 225));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2d.drawString("★ BẢO TÀNG LỊCH SỬ — GIAN VŨ KHÍ", cardX + 16, cardY + 28);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2d.drawString(cabinetItem.getName(), cardX + 16, cardY + 50);

        g2d.setColor(new Color(175, 185, 200));
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.drawString("Mũ cối, AK-47, B-41, Lựu đạn...", cardX + 16, cardY + 68);

        Rectangle docsBounds = weaponDocsButtonItem.getBounds();
        boolean docsHover = weaponDocsButtonItem.isHovered();
        g2d.setColor(docsHover ? new Color(66, 153, 225) : new Color(45, 52, 65));
        g2d.fillRoundRect(docsBounds.x, docsBounds.y, docsBounds.width, docsBounds.height, 8, 8);
        g2d.setColor(docsHover ? Color.WHITE : new Color(66, 153, 225));
        g2d.setStroke(new BasicStroke(1.2f));
        g2d.drawRoundRect(docsBounds.x, docsBounds.y, docsBounds.width, docsBounds.height, 8, 8);

        g2d.setColor(docsHover ? Color.BLACK : Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString(weaponDocsButtonItem.getName(), docsBounds.x + 14, docsBounds.y + 23);

        Rectangle gameBounds = weaponGameButtonItem.getBounds();
        boolean gameHover = weaponGameButtonItem.isHovered();
        g2d.setColor(gameHover ? new Color(37, 99, 235) : new Color(30, 58, 138));
        g2d.fillRoundRect(gameBounds.x, gameBounds.y, gameBounds.width, gameBounds.height, 8, 8);
        g2d.setColor(gameHover ? Color.WHITE : new Color(96, 165, 250));
        g2d.drawRoundRect(gameBounds.x, gameBounds.y, gameBounds.width, gameBounds.height, 8, 8);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString(weaponGameButtonItem.getName(), gameBounds.x + 18, gameBounds.y + 23);
    }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            app.core.GameWindow window = new app.core.GameWindow("Bảo Tàng Lịch Sử VR");
            SceneManager sceneManager = new SceneManager(window);
            DashboardPanel dashboard = new DashboardPanel();
            QuizGamePanel quizGame = new QuizGamePanel();
            TankGamePanel tankGame = new TankGamePanel();       
            ShooterGamePanel shooterGame = new ShooterGamePanel();
            sceneManager.registerScene(dashboard);
            sceneManager.registerScene(quizGame);
            sceneManager.registerScene(tankGame);
            sceneManager.registerScene(shooterGame);
            
            sceneManager.switchScene(DashboardPanel.SCENE_NAME);
            window.display();
        });
    }
}