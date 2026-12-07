package app.dashboard;

import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextPane;

/**
 * Hộp thoại hiển thị hồ sơ lịch sử và thông số kỹ thuật của Xe tăng T-54B số
 * hiệu 843.
 * Kế thừa từ BaseDocsDialog, áp dụng tính Kế Thừa (Inheritance) và Đa Hình
 * (Polymorphism).
 */
public class TankDocsDialog extends BaseDocsDialog {

    private static final Color GOLD_ACCENT = new Color(229, 169, 60);

    public TankDocsDialog(Frame parent) {
        super(parent, "Hồ Sơ Bảo Vật Quốc Gia - Xe Tăng 843", 860, 620);
    }

    @Override
    protected JComponent createBodyContent() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabbedPane.setBackground(CARD_BG);
        tabbedPane.setForeground(Color.DARK_GRAY);

        tabbedPane.addTab("📜 Lịch Sử & Ý Nghĩa", createHistoryTab());
        tabbedPane.addTab("⚙️ Thông Số Kỹ Thuật (Specs)", createSpecsTab());

        return tabbedPane;
    }

    private JScrollPane createHistoryTab() {
        JTextPane textPane = new JTextPane();
        textPane.setContentType("text/html");
        textPane.setEditable(false);
        textPane.setBackground(CARD_BG);
        textPane.setCaretPosition(0);

        String html = "<html><body style='font-family: sans-serif; color: #E6EDF3; padding: 12px; font-size: 13px; line-height: 1.6;'>"
                + "<h3 style='color: #E5A93C; margin-top: 0;'>1. Đơn vị phối thuộc & Kíp xe huyền thoại:</h3>"
                + "<p>Xe tăng T-54B mang số hiệu <b>843</b> thuộc <b>Đại đội 4, Tiểu đoàn 1, Lữ đoàn Tăng - Thiết giáp 203, Quân đoàn 2</b>.</p>"
                + "<ul>"
                + "<li><b>Bùi Quang Thận:</b> Đại đội trưởng — Chỉ huy kiêm Pháo thủ số 2.</li>"
                + "<li><b>Lữ Văn Hỏa:</b> Lái xe.</li>"
                + "<li><b>Thái Bá Minh:</b> Pháo thủ số 1.</li>"
                + "<li><b>Nguyễn Văn Kỷ:</b> Nạp đạn kiêm liên lạc.</li>"
                + "</ul>"
                + "<h3 style='color: #E5A93C;'>2. Giờ phút lịch sử 30/4/1975:</h3>"
                + "<p>Trưa ngày 30 tháng 4 năm 1975, xe tăng 843 dẫn đầu đội hình thọc sâu tiến vào nội đô Sài Gòn. Khi tới Dinh Độc Lập, xe tăng 843 đã <b>húc nghiêng cổng phụ bên trái</b> của Dinh rồi dừng lại do kẹt xích.</p>"
                + "<p>Đại đội trưởng Bùi Quang Thận lập tức mang theo lá cờ Mặt trận Dân tộc Giải phóng miền Nam Việt Nam chạy thẳng lên nóc Dinh Độc Lập kéo cờ lúc <b>11 giờ 30 phút</b>, đánh dấu thời khắc giải phóng hoàn toàn miền Nam, non sông thu về một mối.</p>"
                + "<h3 style='color: #E5A93C;'>3. Giá trị hiện vật:</h3>"
                + "<p>Ngày <b>01/10/2012</b>, Thủ tướng Chính phủ ký quyết định công nhận Xe tăng T-54B mang số hiệu 843 là <b>Bảo vật Quốc gia</b> (đợt đầu tiên). Xe tăng hiện đang được lưu giữ trang trọng tại Bảo tàng Lịch sử Quân sự Việt Nam.</p>"
                + "</body></html>";

        textPane.setText(html);
        textPane.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(50, 60, 75)));
        return scrollPane;
    }

    private JScrollPane createSpecsTab() {
        JTextPane textPane = new JTextPane();
        textPane.setContentType("text/html");
        textPane.setEditable(false);
        textPane.setBackground(CARD_BG);
        textPane.setCaretPosition(0);

        String html = "<html><body style='font-family: sans-serif; color: #E6EDF3; padding: 12px; font-size: 13px; line-height: 1.6;'>"
                + "<h3 style='color: #E5A93C; margin-top: 0;'>Thông số kỹ thuật định danh dòng T-54B:</h3>"
                + "<table style='width: 100%; border-collapse: collapse; color: #E6EDF3;'>"
                + "<tr style='border-bottom: 1px solid #3F4756;'><td style='padding: 6px; font-weight: bold; width: 35%;'>Kiểu loại:</td><td style='padding: 6px;'>Xe tăng chiến đấu chủ lực (Medium / Main Battle Tank)</td></tr>"
                + "<tr style='border-bottom: 1px solid #3F4756;'><td style='padding: 6px; font-weight: bold;'>Quốc gia chế tạo:</td><td style='padding: 6px;'>Liên bang Xô Viết (Liên Xô viện trợ cho QĐND Việt Nam)</td></tr>"
                + "<tr style='border-bottom: 1px solid #3F4756;'><td style='padding: 6px; font-weight: bold;'>Kíp chiến đấu:</td><td style='padding: 6px;'>04 người (Trưởng xe, Lái xe, Pháo thủ, Nạp đạn)</td></tr>"
                + "<tr style='border-bottom: 1px solid #3F4756;'><td style='padding: 6px; font-weight: bold;'>Trọng lượng chiến đấu:</td><td style='padding: 6px;'>36.000 kg (36 tấn)</td></tr>"
                + "<tr style='border-bottom: 1px solid #3F4756;'><td style='padding: 6px; font-weight: bold;'>Kích thước (D x R x C):</td><td style='padding: 6px;'>9.00 m (cả pháo) x 3.27 m x 2.40 m</td></tr>"
                + "<tr style='border-bottom: 1px solid #3F4756;'><td style='padding: 6px; font-weight: bold;'>Vũ khí chính:</td><td style='padding: 6px;'>Pháo rãnh xoắn 100mm D-10T2S (hệ thống ổn định 2 trục STP-2)</td></tr>"
                + "<tr style='border-bottom: 1px solid #3F4756;'><td style='padding: 6px; font-weight: bold;'>Vũ khí phụ:</td><td style='padding: 6px;'>01 súng máy 12.7mm DShK phòng không + 01 súng máy 7.62mm SGMT đồng trục</td></tr>"
                + "<tr style='border-bottom: 1px solid #3F4756;'><td style='padding: 6px; font-weight: bold;'>Động cơ:</td><td style='padding: 6px;'>Diesel V-54 V12 làm mát bằng nước, công suất 520 mã lực (388 kW)</td></tr>"
                + "<tr style='border-bottom: 1px solid #3F4756;'><td style='padding: 6px; font-weight: bold;'>Tốc độ tối đa:</td><td style='padding: 6px;'>50 km/h (đường nhựa), 25 km/h (địa hình dã chiến)</td></tr>"
                + "<tr style='border-bottom: 1px solid #3F4756;'><td style='padding: 6px; font-weight: bold;'>Tầm hoạt động:</td><td style='padding: 6px;'>Khoảng 400 - 500 km</td></tr>"
                + "<tr><td style='padding: 6px; font-weight: bold;'>Vỏ giáp:</td><td style='padding: 6px;'>Thép đúc bán cầu dày tối đa 205mm (tháp pháo), thân xe nghiêng 60° dày 100mm</td></tr>"
                + "</table>"
                + "</body></html>";

        textPane.setText(html);
        textPane.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(50, 60, 75)));
        return scrollPane;
    }

    @Override
    protected String getBadgeText() {
        return "★ BẢO VẬT QUỐC GIA VIỆT NAM ★";
    }

    @Override
    protected String getTitleText() {
        return "XE TĂNG T-54B — SỐ HIỆU 843";
    }

    @Override
    protected String getSubtitleText() {
        return "Hiện vật lịch sử trưa ngày 30/4/1975 • Trưng bày tại Bảo tàng Lịch sử Quân sự Việt Nam";
    }

    @Override
    protected Color getAccentColor() {
        return GOLD_ACCENT;
    }

    @Override
    protected String getGameButtonText() {
        return "🎮 Vào Chơi Minigame Xe Tăng";
    }

    @Override
    protected String getGameSceneTarget() {
        return "TANK_GAME";
    }

    @Override
    protected Color getGameButtonColor() {
        return new Color(40, 140, 70);
    }
}
