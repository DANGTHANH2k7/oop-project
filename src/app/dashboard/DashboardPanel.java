package app.dashboard;

import app.core.AssetLoader;
import app.core.Scene;
import app.core.SceneManager;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class DashboardPanel extends JPanel implements Scene {
    public static final String SCENE_NAME = "DASHBOARD";

    public enum ViewDirection {
        TANK_VIEW("Gian Xe Tăng 843 (Bảo vật Quốc gia)", "app/assets/images/dashboard/1.png"),
        EXHIBIT_VIEW("Gian Kỷ Vật & Vũ Khí Chiến Dịch (180°)", "app/assets/images/dashboard/2.png");

        private final String title;
        private final String imagePath;

        ViewDirection(String title, String imagePath) {
            this.title = title;
            this.imagePath = imagePath;
        }

        public String getTitle() { return title; }
        public String getImagePath() { return imagePath; }
    }

    private ViewDirection currentDirection = ViewDirection.TANK_VIEW;
    private BufferedImage bgTankView, bgExhibitView;
    private final Map<ViewDirection, List<InteractiveItem>> itemsByView = new EnumMap<>(ViewDirection.class);

    private InteractiveItem tankItem, docsButtonItem, gameButtonItem;
    private InteractiveItem cabinetItem, weaponDocsButtonItem, weaponGameButtonItem;
    private InteractiveItem turnButtonItem;

    public DashboardPanel() {
        setPreferredSize(new Dimension(1280, 720));
        setBackground(new Color(20, 24, 33));
        setFocusable(true);

        initInteractiveItems();
        preloadImages();
        setupListeners();
    }

    private void initInteractiveItems() {
        turnButtonItem = new InteractiveItem(
                "btn_turn", "🔄 Quay 180° (Đổi góc)", "Chuyển đổi góc nhìn đối diện 180 độ",
                new Rectangle(530, 640, 220, 48), this::toggleDirection);

        // TANK_VIEW
        List<InteractiveItem> tankItems = new ArrayList<>();
        tankItem = new InteractiveItem("tank_843", "Xe Tăng T-54B (843)", "Tiến vào Dinh Độc Lập 1975",
                new Rectangle(540, 200, 420, 350), this::openTankDocs);
        docsButtonItem = new InteractiveItem("btn_tank_docs", "📖 Xem Chi Tiết (Docs)", "Mở hồ sơ lịch sử",
                new Rectangle(760, 275, 190, 36), this::openTankDocs);
        gameButtonItem = new InteractiveItem("btn_tank_game", "🎮 Vào Trận Địa Xe Tăng", "Chơi Minigame Xe Tăng",
                new Rectangle(760, 320, 190, 36), () -> SceneManager.getInstance().switchScene("TANK_GAME"));

        tankItems.add(docsButtonItem);
        tankItems.add(gameButtonItem);
        tankItems.add(tankItem);
        itemsByView.put(ViewDirection.TANK_VIEW, tankItems);

        // EXHIBIT_VIEW
        List<InteractiveItem> exhibitItems = new ArrayList<>();
        cabinetItem = new InteractiveItem("cabinet_exhibit", "Vũ Khí & Khí Tài", "Gian trưng bày súng & khí tài",
                new Rectangle(350, 220, 580, 400), this::openWeaponDocs);
        weaponDocsButtonItem = new InteractiveItem("btn_weapon_docs", "📖 Xem Hồ Sơ Vũ Khí", "Xem ma trận thông số",
                new Rectangle(540, 310, 200, 36), this::openWeaponDocs);
        weaponGameButtonItem = new InteractiveItem("btn_weapon_game", "🎯 Vào Trường Bắn Pháo", "Chơi Minigame Bắn Súng",
                new Rectangle(540, 355, 200, 36), () -> SceneManager.getInstance().switchScene("SHOOTER_GAME"));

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
            @Override public void mouseMoved(MouseEvent e) { handleMouseMove(e.getX(), e.getY()); }
            @Override public void mouseClicked(MouseEvent e) { handleMouseClick(e.getX(), e.getY()); }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_RIGHT) {
                    toggleDirection();
                }
            }
        });
    }

    private void handleMouseMove(int mx, int my) {
        boolean cursorHand = false;
        turnButtonItem.setHovered(turnButtonItem.contains(mx, my));
        if (turnButtonItem.isHovered()) cursorHand = true;

        List<InteractiveItem> currentItems = itemsByView.get(currentDirection);
        if (currentItems != null) {
            for (InteractiveItem item : currentItems) {
                boolean inside = item.contains(mx, my);
                item.setHovered(inside);
                if (inside) cursorHand = true;
            }
        }
        if (currentDirection == ViewDirection.TANK_VIEW) {
            if (docsButtonItem.isHovered() || gameButtonItem.isHovered()) tankItem.setHovered(true);
        } else {
            if (weaponDocsButtonItem.isHovered() || weaponGameButtonItem.isHovered()) cabinetItem.setHovered(true);
        }
        setCursor(cursorHand ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        repaint();
    }

    private void handleMouseClick(int mx, int my) {
        if (turnButtonItem.contains(mx, my)) { turnButtonItem.triggerClick(); return; }
        List<InteractiveItem> currentItems = itemsByView.get(currentDirection);
        if (currentItems != null) {
            for (InteractiveItem item : currentItems) {
                if (item.contains(mx, my)) { item.triggerClick(); return; }
            }
        }
    }

    public void toggleDirection() {
        currentDirection = (currentDirection == ViewDirection.TANK_VIEW) ? ViewDirection.EXHIBIT_VIEW : ViewDirection.TANK_VIEW;
        resetAllHovers();
        setCursor(Cursor.getDefaultCursor());
        repaint();
    }

    private void resetAllHovers() {
        turnButtonItem.setHovered(false);
        itemsByView.values().forEach(list -> list.forEach(i -> i.setHovered(false)));
    }

    private void openTankDocs() {
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        new TankDocsDialog(parentFrame).setVisible(true);
    }

    private void openWeaponDocs() {
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        new WeaponDocsDialog(parentFrame).setVisible(true);
    }

    @Override public String getSceneName() { return SCENE_NAME; }
    @Override public JPanel getPanel() { return this; }
    @Override public void onEnter() { requestFocusInWindow(); repaint(); }
    @Override public void onExit() { resetAllHovers(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        BufferedImage currentBg = (currentDirection == ViewDirection.TANK_VIEW) ? bgTankView : bgExhibitView;
        if (currentBg != null) g2d.drawImage(currentBg, 0, 0, w, h, null);
        else { g2d.setColor(new Color(25, 28, 35)); g2d.fillRect(0, 0, w, h); }

        drawOverlayBars(g2d, w, h);
        if (currentDirection == ViewDirection.TANK_VIEW) drawTankInteractions(g2d);
        else drawExhibitInteractions(g2d);
        drawHeader(g2d, w);
        drawTurnButton(g2d);
    }

    private void drawOverlayBars(Graphics2D g2d, int w, int h) {
        g2d.setColor(new Color(0, 0, 0, 160)); g2d.fillRect(0, 0, w, 75);
        g2d.setColor(new Color(0, 0, 0, 180)); g2d.fillRect(0, h - 85, w, 85);
    }

    private void drawHeader(Graphics2D g2d, int w) {
        g2d.setColor(new Color(229, 169, 60));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString("🏛️ BẢO TÀNG LỊCH SỬ QUÂN SỰ VIỆT NAM — PHÒNG TRƯNG BÀY ẢO", 28, 26);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 20));
        g2d.drawString(currentDirection.getTitle(), 28, 52);
    }

    private void drawTurnButton(Graphics2D g2d) {
        Rectangle b = turnButtonItem.getBounds();
        g2d.setColor(turnButtonItem.isHovered() ? new Color(229, 169, 60) : new Color(35, 42, 54, 230));
        g2d.fillRoundRect(b.x, b.y, b.width, b.height, 24, 24);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 15));
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(turnButtonItem.getName(), b.x + (b.width - fm.stringWidth(turnButtonItem.getName())) / 2, b.y + 32);
    }

    private void drawTankInteractions(Graphics2D g2d) {
        if (!tankItem.isHovered()) {
            g2d.setColor(new Color(229, 169, 60, 200));
            g2d.fillOval(710, 350, 20, 20);
            return;
        }
        int cardX = 740, cardY = 190, cardW = 230, cardH = 185;
        g2d.setColor(new Color(20, 24, 33, 235));
        g2d.fillRoundRect(cardX, cardY, cardW, cardH, 14, 14);
        g2d.setColor(Color.WHITE);
        g2d.drawString(tankItem.getName(), cardX + 16, cardY + 50);
        
        // Vẽ nút Docs
        Rectangle d = docsButtonItem.getBounds();
        g2d.setColor(docsButtonItem.isHovered() ? new Color(229, 169, 60) : new Color(45, 52, 65));
        g2d.fillRect(d.x, d.y, d.width, d.height);
        g2d.setColor(Color.WHITE);
        g2d.drawString(docsButtonItem.getName(), d.x + 10, d.y + 22);

        // Vẽ nút Game
        Rectangle gm = gameButtonItem.getBounds();
        g2d.setColor(gameButtonItem.isHovered() ? new Color(46, 160, 67) : new Color(34, 75, 48));
        g2d.fillRect(gm.x, gm.y, gm.width, gm.height);
        g2d.setColor(Color.WHITE);
        g2d.drawString(gameButtonItem.getName(), gm.x + 10, gm.y + 22);
    }

    private void drawExhibitInteractions(Graphics2D g2d) {
        if (!cabinetItem.isHovered()) {
            g2d.setColor(new Color(66, 153, 225, 200));
            g2d.fillOval(630, 390, 20, 20);
            return;
        }
        int cardX = 520, cardY = 220, cardW = 240, cardH = 185;
        g2d.setColor(new Color(20, 24, 33, 235));
        g2d.fillRoundRect(cardX, cardY, cardW, cardH, 14, 14);
        g2d.setColor(Color.WHITE);
        g2d.drawString(cabinetItem.getName(), cardX + 16, cardY + 50);

        // Vẽ nút Docs Vũ khí
        Rectangle d = weaponDocsButtonItem.getBounds();
        g2d.setColor(weaponDocsButtonItem.isHovered() ? new Color(66, 153, 225) : new Color(45, 52, 65));
        g2d.fillRect(d.x, d.y, d.width, d.height);
        g2d.setColor(Color.WHITE);
        g2d.drawString(weaponDocsButtonItem.getName(), d.x + 10, d.y + 22);

        // Vẽ nút Game Bắn súng
        Rectangle gm = weaponGameButtonItem.getBounds();
        g2d.setColor(weaponGameButtonItem.isHovered() ? new Color(37, 99, 235) : new Color(30, 58, 138));
        g2d.fillRect(gm.x, gm.y, gm.width, gm.height);
        g2d.setColor(Color.WHITE);
        g2d.drawString(weaponGameButtonItem.getName(), gm.x + 10, gm.y + 22);
    }
}