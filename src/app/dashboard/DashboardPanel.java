package app.dashboard;

import app.core.Scene;
import app.core.SceneManager;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 * Giao diện Dashboard chính (Phòng điều khiển/Phòng học tương tác).
 * Cho phép di chuột phát sáng và bấm vào đồ vật để mở minigame hoặc xem thông
 * tin.
 */
public class DashboardPanel extends JPanel implements Scene {
    public static final String SCENE_NAME = "DASHBOARD";

    private final List<InteractiveItem> items = new ArrayList<>();

    public DashboardPanel() {
        setPreferredSize(new Dimension(1280, 720));
        setBackground(new Color(20, 24, 33));

        initItems();
        setupMouseListeners();
    }

    private void initItems() {
        // Item 1: Minigame Xe Tăng
        items.add(new InteractiveItem(
                "tank_game",
                "🎮 Trận Địa Xe Tăng",
                "Chơi Minigame Battle Tank 2D",
                new Rectangle(200, 260, 250, 100),
                () -> SceneManager.getInstance().switchScene(app.games.tank.TankGamePanel.SCENE_NAME)));

        // Item 2: Minigame Bắn Súng
        items.add(new InteractiveItem(
                "shooter_game",
                "🎯 Trường Bắn Pháo",
                "Chơi Minigame Target Shooter 2D",
                new Rectangle(515, 260, 250, 100),
                () -> SceneManager.getInstance().switchScene("SHOOTER_GAME")));

        // Item 3: Bảng Thông Tin Đồ Án
        items.add(new InteractiveItem(
                "project_info",
                "ℹ️ Thông Tin Đồ Án",
                "Thông tin thành viên và đồ án OOP",
                new Rectangle(830, 260, 250, 100),
                () -> JOptionPane.showMessageDialog(
                        this,
                        "Đồ án Lập trình Hướng đối tượng (OOP)\nJava 17 Swing Game Project\nĐại học Bách Khoa Hà Nội (HUST)",
                        "Thông Tin Dự Án",
                        JOptionPane.INFORMATION_MESSAGE)));
    }

    private void setupMouseListeners() {
        MouseAdapter mouseAdapter = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                boolean anyHover = false;
                for (InteractiveItem item : items) {
                    boolean inside = item.contains(e.getX(), e.getY());
                    item.setHovered(inside);
                    if (inside) {
                        anyHover = true;
                    }
                }
                setCursor(anyHover ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                for (InteractiveItem item : items) {
                    if (item.contains(e.getX(), e.getY())) {
                        item.triggerClick();
                        break;
                    }
                }
            }
        };

        addMouseListener(mouseAdapter);
        addMouseMotionListener(mouseAdapter);
    }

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
        // Đặt lại trạng thái nếu cần
        repaint();
    }

    @Override
    public void onExit() {
        // Hủy hover khi rời Scene
        for (InteractiveItem item : items) {
            item.setHovered(false);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Header Title
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 36));
        g2d.drawString("DASHBOARD - TRUNG TÂM ĐIỀU KHIỂN", 280, 120);

        g2d.setFont(new Font("SansSerif", Font.PLAIN, 18));
        g2d.setColor(new Color(160, 180, 205));
        g2d.drawString("Di chuột và bấm vào các mục bên dưới để khám phá minigames hoặc thông tin", 310, 170);

        // Vẽ các item
        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        for (InteractiveItem item : items) {
            item.render(g2d);
        }

        // Footer hướng dẫn
        g2d.setFont(new Font("SansSerif", Font.ITALIC, 14));
        g2d.setColor(new Color(120, 140, 160));
        g2d.drawString("Mẹo: Khi vào Minigame, nhấn phím ESC để quay trở lại Dashboard.", 430, 620);
    }
}
