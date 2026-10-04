package app.dashboard;

import java.awt.Color;
import java.awt.Frame;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;

public class WeaponDocsDialog extends BaseDocsDialog {

    private static final Color CYAN_ACCENT = new Color(66, 153, 225);

    public WeaponDocsDialog(Frame parent) {
        super(parent, "Hồ Sơ Vũ Khí Chiến Dịch 1975", 1020, 680);
    }

    @Override
    protected JComponent createBodyContent() {
        JTextPane textPane = new JTextPane();
        textPane.setContentType("text/html");
        textPane.setEditable(false);
        textPane.setBackground(CARD_BG);
        textPane.setText("<html><body style='font-family:sans-serif; color:#E6EDF3; padding:10px;'>"
                + "<p style='color:#79C0FF; font-weight:bold;'>❖ MA TRẬN VŨ KHÍ CHIẾN DỊCH:</p>"
                + "<table border='1' style='width:100%; color:white;'>"
                + "<tr><td>🪖 Mũ cối</td><td>🔫 AK-47</td><td>🚀 B-41</td><td>💣 Lựu đạn</td></tr>"
                + "</table></body></html>");
        return new JScrollPane(textPane);
    }

    @Override protected String getBadgeText() { return "★ HIỆN VẬT CHIẾN DỊCH ★"; }
    @Override protected String getTitleText() { return "DANH MỤC VŨ KHÍ & TRANG BỊ"; }
    @Override protected String getSubtitleText() { return "Phân loại vũ khí bộ binh và khí tài thông tin"; }
    @Override protected Color getAccentColor() { return CYAN_ACCENT; }
    @Override protected String getGameButtonText() { return "🎯 Vào Chơi Minigame Bắn Súng"; }
    @Override protected String getGameSceneTarget() { return "SHOOTER_GAME"; }
    @Override protected Color getGameButtonColor() { return new Color(37, 99, 235); }
}