package app.dashboard;

import app.core.SceneManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.KeyEvent;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.border.EmptyBorder;

/**
 * Lớp trừu tượng cơ sở (Base Class) cho các hộp thoại tài liệu bảo tàng (Docs
 * Dialog).
 * Thể hiện đầy đủ 4 trụ cột OOP:
 * - Tính Trừu Tượng (Abstraction): Định nghĩa khung mẫu giao diện (Template
 * Method Pattern)
 * và các hàm trừu tượng cho nội dung, tiêu đề, mục tiêu minigame.
 * - Tính Đóng Gói (Encapsulation): Đóng gói toàn bộ cấu hình modal, phím tắt
 * ESC, màu sắc theme.
 * - Tính Kế Thừa (Inheritance): Là lớp cha của TankDocsDialog và
 * WeaponDocsDialog.
 * - Tính Đa Hình (Polymorphism): Các lớp con định nghĩa nội dung riêng biệt và
 * nút chuyển game tương ứng.
 */
public abstract class BaseDocsDialog extends JDialog {

    // Các hằng số màu sắc giao diện bảo tàng (Encapsulated Constants)
    protected static final Color BG_DARK = new Color(24, 27, 34);
    protected static final Color CARD_BG = new Color(33, 38, 48);
    protected static final Color TEXT_MUTED = new Color(175, 185, 200);

    public BaseDocsDialog(Frame parent, String windowTitle, int width, int height) {
        super(parent, windowTitle, true);
        setSize(width, height);
        setLocationRelativeTo(parent);
        setResizable(false);

        initLayout();
        setupKeyBindings();
    }

    /**
     * Khởi tạo bố cục tổng thể theo mô hình Template Method.
     */
    private void initLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setBackground(BG_DARK);
        mainPanel.setBorder(new EmptyBorder(20, 24, 20, 24));

        // 1. Header (Template Method)
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);

        // 2. Nội dung chính đa hình do lớp con cung cấp
        mainPanel.add(createBodyContent(), BorderLayout.CENTER);

        // 3. Footer hành động (Chơi game + Đóng)
        mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    /**
     * Đăng ký phím tắt ESC toàn cục cho dialog.
     */
    private void setupKeyBindings() {
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(BG_DARK);

        JLabel badge = new JLabel(getBadgeText());
        badge.setFont(new Font("SansSerif", Font.BOLD, 12));
        badge.setForeground(getAccentColor());

        JLabel title = new JLabel(getTitleText());
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(getSubtitleText());
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_MUTED);

        header.add(badge);
        header.add(Box.createVerticalStrut(4));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);

        return header;
    }

    private JPanel createFooterPanel() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        footer.setBackground(BG_DARK);

        String targetScene = getGameSceneTarget();
        if (targetScene != null && !targetScene.isBlank()) {
            JButton playBtn = new JButton(getGameButtonText());
            playBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
            playBtn.setBackground(getGameButtonColor());
            playBtn.setForeground(Color.BLACK);
            playBtn.setFocusPainted(false);
            playBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            playBtn.setPreferredSize(new Dimension(270, 42));
            playBtn.addActionListener(e -> {
                dispose();
                SceneManager.getInstance().switchScene(targetScene);
            });
            footer.add(playBtn);
        }

        JButton closeBtn = new JButton("Đóng (ESC)");
        closeBtn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        closeBtn.setBackground(new Color(60, 68, 80));
        closeBtn.setForeground(Color.BLACK);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.setPreferredSize(new Dimension(120, 42));
        closeBtn.addActionListener(e -> dispose());

        footer.add(closeBtn);

        return footer;
    }

    // ================= CÁC PHƯƠNG THỨC TRỪU TƯỢNG (ABSTRACTION & POLYMORPHISM)
    // =================

    /**
     * Nội dung chính của Dialog do lớp con cung cấp.
     */
    protected abstract JComponent createBodyContent();

    /**
     * Dòng huy hiệu badge ở đầu tiêu đề.
     */
    protected abstract String getBadgeText();

    /**
     * Tiêu đề chính của hồ sơ.
     */
    protected abstract String getTitleText();

    /**
     * Tiêu đề phụ mô tả ngắn.
     */
    protected abstract String getSubtitleText();

    /**
     * Màu sắc chủ đạo (Accent Color).
     */
    protected abstract Color getAccentColor();

    /**
     * Tên nút bấm chuyển vào minigame (trả về null nếu hộp thoại chỉ hiển thị hồ sơ).
     */
    protected String getGameButtonText() {
        return null;
    }

    /**
     * Tên Scene định danh đích cần chuyển cảnh đến trong SceneManager.
     */
    protected String getGameSceneTarget() {
        return null;
    }

    /**
     * Màu nền của nút vào chơi minigame.
     */
    protected Color getGameButtonColor() {
        return null;
    }
}
