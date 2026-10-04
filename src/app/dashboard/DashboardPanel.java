package app.dashboard;

import app.core.AssetLoader;
import app.core.Scene;
import app.core.SceneManager;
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

/**
 * Giao diện Dashboard Bảo Tàng Ảo 180 độ đạt chuẩn mực 4 Trụ Cột OOP & Nguyên
 * lý SOLID:
 * 1. Đóng gói (Encapsulation): Bảo vệ toàn bộ trạng thái hình ảnh, góc nhìn và
 * thực thể tương tác.
 * 2. Kế thừa (Inheritance): Kế thừa JPanel của Swing, tích hợp sâu vào cây phân
 * cấp giao diện.
 * 3. Đa hình (Polymorphism):
 * - Hiện thực interface Scene để SceneManager điều hướng vòng đời (onEnter,
 * onExit).
 * - Quản lý InteractiveItem theo danh mục đa hình (EnumMap<ViewDirection,
 * List<InteractiveItem>>),
 * loại bỏ hoàn toàn các khối if-else thủ công khi bắt sự kiện chuột.
 * 4. Trừu tượng (Abstraction): Ẩn giấu chi tiết nạp file và cache ảnh qua
 * AssetLoader.
 */
public class DashboardPanel extends JPanel implements Scene {
    public static final String SCENE_NAME = "DASHBOARD";

    /**
     * Enum quản lý các góc nhìn bảo tàng 180° (State Pattern).
     */
    public enum ViewDirection {
        TANK_VIEW("Gian Xe Tăng 843 (Bảo vật Quốc gia)", "assets/images/dashboard/1.png"),
        EXHIBIT_VIEW("Gian Kỷ Vật & Vũ Khí Chiến Dịch (180°)", "assets/images/dashboard/2.png");

        private final String title;
        private final String imagePath;

        ViewDirection(String title, String imagePath) {
            this.title = title;
            this.imagePath = imagePath;
        }

        public String getTitle() {
            return title;
        }

        public String getImagePath() {
            return imagePath;
        }
    }

    private ViewDirection currentDirection = ViewDirection.TANK_VIEW;

    // Cache hình ảnh nền
    private BufferedImage bgTankView;
    private BufferedImage bgExhibitView;

    // Quản lý đa hình danh sách InteractiveItem theo từng góc nhìn (OCP -
    // Open/Closed Principle)
    private final Map<ViewDirection, List<InteractiveItem>> itemsByView = new EnumMap<>(ViewDirection.class);

    // Tham chiếu tiện ích phục vụ render chi tiết
    private InteractiveItem tankItem;
    private InteractiveItem docsButtonItem;
    private InteractiveItem gameButtonItem;

    private InteractiveItem cabinetItem;
    private InteractiveItem weaponDocsButtonItem;
    private InteractiveItem weaponGameButtonItem;

    private InteractiveItem turnButtonItem;

    public DashboardPanel() {
        setPreferredSize(new Dimension(1280, 720));
        setBackground(new Color(20, 24, 33));
        setFocusable(true);

        initInteractiveItems();
        preloadImages();
        setupListeners();
    }

    /**
     * Khởi tạo các thực thể tương tác theo từng góc nhìn (Data-driven
     * Initialization).
     */
    private void initInteractiveItems() {
        // Nút xoay 180° toàn cục
        turnButtonItem = new InteractiveItem(
                "btn_turn",
                "🔄 Quay 180° (Đổi góc)",
                "Chuyển đổi góc nhìn đối diện 180 độ",
                new Rectangle(530, 640, 220, 48),
                this::toggleDirection);

        // ================= GIAN XE TĂNG 843 (TANK_VIEW) =================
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

        // Thứ tự ưu tiên bắt sự kiện click: các nút con trước, hiện vật sau
        tankItems.add(docsButtonItem);
        tankItems.add(gameButtonItem);
        tankItems.add(tankItem);
        itemsByView.put(ViewDirection.TANK_VIEW, tankItems);

        // ================= GIAN KỶ VẬT & VŨ KHÍ (EXHIBIT_VIEW) =================
        List<InteractiveItem> exhibitItems = new ArrayList<>();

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

        exhibitItems.add(weaponDocsButtonItem);
        exhibitItems.add(weaponGameButtonItem);
        exhibitItems.add(cabinetItem);
        itemsByView.put(ViewDirection.EXHIBIT_VIEW, exhibitItems);
    }

    private void preloadImages() {
        bgTankView = AssetLoader.loadImage(ViewDirection.TANK_VIEW.getImagePath());
        bgExhibitView = AssetLoader.loadImage(ViewDirection.EXHIBIT_VIEW.getImagePath());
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

        // Bắt phím Space / Mũi tên để quay 180°
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE ||
                        e.getKeyCode() == KeyEvent.VK_LEFT ||
                        e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    toggleDirection();
                }
            }
        });
    }

    /**
     * Xử lý di chuột đa hình: Duyệt qua danh sách đối tượng của góc nhìn hiện tại.
     */
    private void handleMouseMove(int mx, int my) {
        boolean cursorHand = false;

        // 1. Kiểm tra nút quay 180°
        turnButtonItem.setHovered(turnButtonItem.contains(mx, my));
        if (turnButtonItem.isHovered()) {
            cursorHand = true;
        }

        // 2. Duyệt đa hình qua danh sách thực thể của góc nhìn hiện tại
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

        // Đồng bộ trạng thái hover cha-con để vẽ card thông tin nổi
        if (currentDirection == ViewDirection.TANK_VIEW) {
            boolean anyTankChildHovered = docsButtonItem.isHovered() || gameButtonItem.isHovered();
            if (anyTankChildHovered) {
                tankItem.setHovered(true);
            }
        } else {
            boolean anyCabinetChildHovered = weaponDocsButtonItem.isHovered() || weaponGameButtonItem.isHovered();
            if (anyCabinetChildHovered) {
                cabinetItem.setHovered(true);
            }
        }

        setCursor(cursorHand ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        repaint();
    }

    /**
     * Xử lý click chuột đa hình: Kích hoạt triggerClick() của item tương ứng.
     */
    private void handleMouseClick(int mx, int my) {
        // 1. Kiểm tra nút Quay 180°
        if (turnButtonItem.contains(mx, my)) {
            turnButtonItem.triggerClick();
            return;
        }

        // 2. Duyệt đa hình thực thi hành động click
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
     * Chuyển đổi trạng thái góc nhìn 180°.
     */
    public void toggleDirection() {
        currentDirection = (currentDirection == ViewDirection.TANK_VIEW)
                ? ViewDirection.EXHIBIT_VIEW
                : ViewDirection.TANK_VIEW;

        resetAllHovers();
        setCursor(Cursor.getDefaultCursor());
        repaint();
    }

    private void resetAllHovers() {
        turnButtonItem.setHovered(false);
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

    // ================= IMPLEMENTATION CỦA INTERFACE SCENE =================

    @Override
    public String getSceneName() {
        return SCENE_NAME;
    }

    @Override
    public JPanel getPanel() {
        return this;
    }

    @Override
    public void onEnter() {
        requestFocusInWindow();
        repaint();
    }

    @Override
    public void onExit() {
        resetAllHovers();
    }

    // ================= PIPELINE ĐỒ HỌA 2D (PAINTCOMPONENT) =================

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth();
        int h = getHeight();

        // 1. Vẽ ảnh nền 180 độ
        BufferedImage currentBg = (currentDirection == ViewDirection.TANK_VIEW) ? bgTankView : bgExhibitView;
        if (currentBg != null) {
            g2d.drawImage(currentBg, 0, 0, w, h, null);
        } else {
            g2d.setColor(new Color(25, 28, 35));
            g2d.fillRect(0, 0, w, h);
        }

        // 2. Lớp phủ viền tối góc (Vignette)
        drawOverlayBars(g2d, w, h);

        // 3. Render các tương tác theo từng góc nhìn
        if (currentDirection == ViewDirection.TANK_VIEW) {
            drawTankInteractions(g2d);
        } else {
            drawExhibitInteractions(g2d);
        }

        // 4. Vẽ Header & Footer UI
        drawHeader(g2d, w);
        drawTurnButton(g2d);
    }

    private void drawOverlayBars(Graphics2D g2d, int w, int h) {
        // Gradient tối nhẹ ở đỉnh
        g2d.setColor(new Color(0, 0, 0, 160));
        g2d.fillRect(0, 0, w, 75);

        // Gradient tối ở đáy cho thanh điều khiển
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(0, h - 85, w, 85);
    }

    private void drawHeader(Graphics2D g2d, int w) {
        g2d.setColor(new Color(229, 169, 60)); // Gold
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString("🏛️ BẢO TÀNG LỊCH SỬ QUÂN SỰ VIỆT NAM — PHÒNG TRƯNG BÀY ẢO", 28, 26);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2d.drawString(currentDirection.getTitle(), 28, 52);

        String viewTag = (currentDirection == ViewDirection.TANK_VIEW) ? "GÓC NHÌN: 0° (CHÍNH DIỆN)"
                : "GÓC NHÌN: 180° (ĐỐI DIỆN)";
        g2d.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2d.setColor(new Color(180, 200, 220));
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(viewTag, w - fm.stringWidth(viewTag) - 28, 42);
    }

    private void drawTurnButton(Graphics2D g2d) {
        Rectangle bounds = turnButtonItem.getBounds();
        int bx = bounds.x;
        int by = bounds.y;
        int bw = bounds.width;
        int bh = bounds.height;

        boolean hovered = turnButtonItem.isHovered();
        Color btnBg = hovered ? new Color(229, 169, 60) : new Color(35, 42, 54, 230);
        Color btnBorder = hovered ? Color.WHITE : new Color(229, 169, 60, 200);
        Color textColor = hovered ? Color.BLACK : Color.WHITE;

        g2d.setColor(btnBg);
        g2d.fillRoundRect(bx, by, bw, bh, 24, 24);

        g2d.setColor(btnBorder);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(bx, by, bw, bh, 24, 24);

        g2d.setColor(textColor);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 15));
        String text = turnButtonItem.getName();
        FontMetrics fm = g2d.getFontMetrics();
        int tx = bx + (bw - fm.stringWidth(text)) / 2;
        int ty = by + (bh + fm.getAscent() - fm.getDescent()) / 2;
        g2d.drawString(text, tx, ty);

        g2d.setColor(new Color(170, 185, 205));
        g2d.setFont(new Font("SansSerif", Font.ITALIC, 13));
        g2d.drawString("💡 Phím tắt: [Space] hoặc [← / →] để xoay 180°", 30, 668);
        g2d.drawString("Di chuột vào hiện vật để tương tác", 980, 668);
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

        // 1. Viền quang học quanh xe tăng
        g2d.setColor(new Color(229, 169, 60, 150));
        g2d.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[] { 8, 6 }, 0));
        g2d.drawRoundRect(tankBounds.x, tankBounds.y, tankBounds.width, tankBounds.height, 16, 16);

        // 2. Khung thẻ thông tin nổi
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

        // Nút 1: Đọc Docs Xe Tăng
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

        // Nút 2: Vào chơi Minigame Xe Tăng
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

        // 1. Highlight viền tủ kính
        g2d.setColor(new Color(66, 153, 225, 150));
        g2d.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[] { 8, 6 }, 0));
        g2d.drawRoundRect(cabBounds.x, cabBounds.y, cabBounds.width, cabBounds.height, 16, 16);

        // 2. Khung thẻ thông tin nổi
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

        // Nút 1: Đọc Docs Vũ Khí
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

        // Nút 2: Vào chơi Minigame Bắn Súng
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
}
