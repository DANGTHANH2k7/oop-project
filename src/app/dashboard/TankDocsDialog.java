package app.dashboard;

import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextPane;

public class TankDocsDialog extends BaseDocsDialog {

    private static final Color GOLD_ACCENT = new Color(229, 169, 60);

    public TankDocsDialog(Frame parent) {
        super(parent, "Hồ Sơ Bảo Vật Quốc Gia - Xe Tăng 843", 860, 620);
    }

    @Override
    protected JComponent createBodyContent() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabbedPane.addTab("📜 Lịch Sử & Ý Nghĩa", createHistoryTab());
        tabbedPane.addTab("⚙️ Thông Số Kỹ Thuật", createSpecsTab());
        return tabbedPane;
    }

    private JScrollPane createHistoryTab() {
        JTextPane textPane = new JTextPane();
        textPane.setContentType("text/html");
        textPane.setEditable(false);
        textPane.setBackground(CARD_BG);
        textPane.setText("<html><body style='font-family:sans-serif; color:#E6EDF3; padding:12px;'>"
                + "<h3 style='color:#E5A93C;'>1. Giờ phút lịch sử 30/4/1975:</h3>"
                + "<p>Xe tăng 843 đã húc nghiêng cổng phụ Dinh Độc Lập trưa ngày 30/4/1975...</p></body></html>");
        return new JScrollPane(textPane);
    }

    private JScrollPane createSpecsTab() {
        JTextPane textPane = new JTextPane();
        textPane.setContentType("text/html");
        textPane.setEditable(false);
        textPane.setBackground(CARD_BG);
        textPane.setText("<html><body style='font-family:sans-serif; color:#E6EDF3; padding:12px;'>"
                + "<h3 style='color:#E5A93C;'>Thông số kỹ thuật T-54B:</h3>"
                + "<li>Trọng lượng: 36 tấn</li><li>Vũ khí: Pháo 100mm</li></body></html>");
        return new JScrollPane(textPane);
    }

    @Override protected String getBadgeText() { return "★ BẢO VẬT QUỐC GIA ★"; }
    @Override protected String getTitleText() { return "XE TĂNG T-54B — SỐ HIỆU 843"; }
    @Override protected String getSubtitleText() { return "Hiện vật tại Bảo tàng Lịch sử Quân sự Việt Nam"; }
    @Override protected Color getAccentColor() { return GOLD_ACCENT; }
    @Override protected String getGameButtonText() { return "🎮 Vào Chơi Minigame Xe Tăng"; }
    @Override protected String getGameSceneTarget() { return "TANK_GAME"; }
    @Override protected Color getGameButtonColor() { return new Color(40, 140, 70); }
}