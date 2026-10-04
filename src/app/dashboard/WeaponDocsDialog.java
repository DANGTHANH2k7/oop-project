package app.dashboard;

import java.awt.Color;
import java.awt.Frame;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JScrollPane;
import javax.swing.JTextPane;

/**
 * Hộp thoại hiển thị hồ sơ tài liệu ma trận vũ khí & khí tài chiến dịch 1975.
 * Kế thừa từ BaseDocsDialog, áp dụng tính Kế Thừa (Inheritance) và Đa Hình
 * (Polymorphism).
 */
public class WeaponDocsDialog extends BaseDocsDialog {

    private static final Color CYAN_ACCENT = new Color(66, 153, 225);

    public WeaponDocsDialog(Frame parent) {
        super(parent, "Hồ Sơ Vũ Khí & Khí Tài Chiến Dịch 1975", 1020, 680);
    }

    @Override
    protected JComponent createBodyContent() {
        JTextPane textPane = new JTextPane();
        textPane.setContentType("text/html");
        textPane.setEditable(false);
        textPane.setBackground(CARD_BG);
        textPane.setCaretPosition(0);

        String html = "<html><body style='font-family: sans-serif; color: #E6EDF3; padding: 10px; font-size: 13px; line-height: 1.5;'>"
                + "<p style='color: #79C0FF; font-size: 14px; font-weight: bold; margin-bottom: 12px;'>"
                + "❖ MA TRẬN PHÂN LOẠI & MÔ TẢ TRANG THIẾT BỊ CHIẾN DỊCH:</p>"

                + "<table style='width: 100%; border-collapse: separate; border-spacing: 8px;'>"
                // ================= HÀNG 1: TÊN & CHỦNG LOẠI =================
                + "<tr>"
                // Cột 1: Mũ cối
                + "<td style='background-color: #2D3748; border-top: 3px solid #68D391; border-radius: 6px; padding: 12px; width: 20%; vertical-align: top;'>"
                + "<div style='font-size: 22px; margin-bottom: 4px;'>🪖</div>"
                + "<b style='color: #68D391; font-size: 14px;'>MŨ CỐI BỘ ĐỘI</b><br>"
                + "<span style='color: #A0AEC0; font-size: 11px;'>Trang bị bảo hộ dã chiến</span>"
                + "</td>"

                // Cột 2: Súng AK-47
                + "<td style='background-color: #2D3748; border-top: 3px solid #63B3ED; border-radius: 6px; padding: 12px; width: 20%; vertical-align: top;'>"
                + "<div style='font-size: 22px; margin-bottom: 4px;'>🔫</div>"
                + "<b style='color: #63B3ED; font-size: 14px;'>SÚNG AK-47</b><br>"
                + "<span style='color: #A0AEC0; font-size: 11px;'>Súng trường tiến công 7.62mm</span>"
                + "</td>"

                // Cột 3: Súng B-41
                + "<td style='background-color: #2D3748; border-top: 3px solid #F6AD55; border-radius: 6px; padding: 12px; width: 20%; vertical-align: top;'>"
                + "<div style='font-size: 22px; margin-bottom: 4px;'>🚀</div>"
                + "<b style='color: #F6AD55; font-size: 14px;'>SÚNG CHỐNG TĂNG B-41</b><br>"
                + "<span style='color: #A0AEC0; font-size: 11px;'>Hỏa lực diệt tăng RPG-7</span>"
                + "</td>"

                // Cột 4: Lựu đạn
                + "<td style='background-color: #2D3748; border-top: 3px solid #FC8181; border-radius: 6px; padding: 12px; width: 20%; vertical-align: top;'>"
                + "<div style='font-size: 22px; margin-bottom: 4px;'>💣</div>"
                + "<b style='color: #FC8181; font-size: 14px;'>LỰU ĐẠN CHIẾN THUẬT</b><br>"
                + "<span style='color: #A0AEC0; font-size: 11px;'>Lựu đạn mỏ vịt / chày</span>"
                + "</td>"

                // Cột 5: Máy vô tuyến
                + "<td style='background-color: #2D3748; border-top: 3px solid #B794F4; border-radius: 6px; padding: 12px; width: 20%; vertical-align: top;'>"
                + "<div style='font-size: 22px; margin-bottom: 4px;'>📻</div>"
                + "<b style='color: #B794F4; font-size: 14px;'>MÁY VÔ TUYẾN 71-B</b><br>"
                + "<span style='color: #A0AEC0; font-size: 11px;'>Khí tài thông tin liên lạc</span>"
                + "</td>"
                + "</tr>"

                // ================= HÀNG 2: MÔ TẢ TƯƠNG ỨNG =================
                + "<tr>"
                // Mô tả Mũ cối
                + "<td style='background-color: #1A202C; border: 1px solid #4A5568; border-radius: 6px; padding: 12px; vertical-align: top; font-size: 12px; color: #E2E8F0;'>"
                + "<b style='color: #68D391;'>• Xuất xứ:</b> Việt Nam / Trung Quốc chế tạo.<br><br>"
                + "<b style='color: #68D391;'>• Cấu tạo:</b> Làm từ bột giấy ép hoặc nhựa tổng hợp, bọc vải dù dã chiến, gắn huy hiệu sao vàng.<br><br>"
                + "<b style='color: #68D391;'>• Vai trò:</b> Biểu tượng bất tử của anh Bộ đội Cụ Hồ, chống mảnh pháo, che nắng mưa trên mọi nẻo đường hành quân."
                + "</td>"

                // Mô tả Súng AK-47
                + "<td style='background-color: #1A202C; border: 1px solid #4A5568; border-radius: 6px; padding: 12px; vertical-align: top; font-size: 12px; color: #E2E8F0;'>"
                + "<b style='color: #63B3ED;'>• Cỡ đạn:</b> 7.62 x 39 mm M43.<br><br>"
                + "<b style='color: #63B3ED;'>• Tốc độ bắn:</b> 600 phát/phút; tầm bắn hiệu quả 400m.<br><br>"
                + "<b style='color: #63B3ED;'>• Hộp tiếp đạn:</b> 30 viên.<br><br>"
                + "<b style='color: #63B3ED;'>• Đặc tính:</b> Cực kỳ bền bỉ, không kẹt đạn dù ngâm bùn nước, là vũ khí tiêu chuẩn của bộ binh thọc sâu."
                + "</td>"

                // Mô tả Súng B-41
                + "<td style='background-color: #1A202C; border: 1px solid #4A5568; border-radius: 6px; padding: 12px; vertical-align: top; font-size: 12px; color: #E2E8F0;'>"
                + "<b style='color: #F6AD55;'>• Cỡ đạn:</b> Đạn lõm PG-7V đường kính 85mm.<br><br>"
                + "<b style='color: #F6AD55;'>• Tầm bắn:</b> 200m - 500m.<br><br>"
                + "<b style='color: #F6AD55;'>• Khả năng xuyên giáp:</b> 260mm - 300mm thép đồng nhất.<br><br>"
                + "<b style='color: #F6AD55;'>• Chiến tích:</b> Tiêu diệt xe tăng M48, xe bọc thép M113 và hầm ngầm kiên cố của đối phương."
                + "</td>"

                // Mô tả Lựu đạn
                + "<td style='background-color: #1A202C; border: 1px solid #4A5568; border-radius: 6px; padding: 12px; vertical-align: top; font-size: 12px; color: #E2E8F0;'>"
                + "<b style='color: #FC8181;'>• Phân loại:</b> Lựu đạn nổ phá F1 mỏ vịt và lựu đạn chày cán gỗ.<br><br>"
                + "<b style='color: #FC8181;'>• Thời gian nổ:</b> 3.2 - 4.2 giây sau khi giật chốt.<br><br>"
                + "<b style='color: #FC8181;'>• Bán kính sát thương:</b> 5m - 20m.<br><br>"
                + "<b style='color: #FC8181;'>• Công dụng:</b> Đánh gần trong công sự, chiếm giữ các chốt chặn và các phòng ban chỉ huy."
                + "</td>"

                // Mô tả Máy vô tuyến 71-B
                + "<td style='background-color: #1A202C; border: 1px solid #4A5568; border-radius: 6px; padding: 12px; vertical-align: top; font-size: 12px; color: #E2E8F0;'>"
                + "<b style='color: #B794F4;'>• Chức năng:</b> Máy thu phát sóng ngắn (HF) vô tuyến điện báo/thoại dã chiến.<br><br>"
                + "<b style='color: #B794F4;'>• Cự ly liên lạc:</b> 20km - 50km.<br><br>"
                + "<b style='color: #B794F4;'>• Ý nghĩa:</b> 'Mạch máu' giữ liên lạc thông suốt giữa Bộ Tư lệnh Chiến dịch với các mũi tiến công của Quân đoàn 2."
                + "</td>"
                + "</tr>"
                + "</table>"

                + "<br><div style='background-color: #2D3748; padding: 10px; border-left: 4px solid #4299E1; border-radius: 4px; font-size: 12px;'>"
                + "💡 <b>Mẹo luyện tập:</b> Bạn có thể bấm nút <b>'Vào Chơi Minigame Bắn Súng'</b> bên dưới để thử tài ngắm bắn và điều khiển pháo phòng thủ!"
                + "</div>"
                + "</body></html>";

        textPane.setText(html);
        textPane.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JScrollPane scrollPane = new JScrollPane(textPane);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(55, 65, 81)));
        return scrollPane;
    }

    @Override
    protected String getBadgeText() {
        return "★ BẢO TÀNG LỊCH SỬ QUÂN SỰ VIỆT NAM — HIỆN VẬT CHIẾN DỊCH ★";
    }

    @Override
    protected String getTitleText() {
        return "DANH MỤC VŨ KHÍ & TRANG BỊ CHIẾN ĐẤU (1975)";
    }

    @Override
    protected String getSubtitleText() {
        return "Ma trận phân loại vũ khí bộ binh, chống tăng và khí tài thông tin liên lạc thọc sâu";
    }

    @Override
    protected Color getAccentColor() {
        return CYAN_ACCENT;
    }

    @Override
    protected String getGameButtonText() {
        return "🎯 Vào Chơi Minigame Bắn Súng";
    }

    @Override
    protected String getGameSceneTarget() {
        return "SHOOTER_GAME";
    }

    @Override
    protected Color getGameButtonColor() {
        return new Color(37, 99, 235);
    }
}
