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
 * Lớp trừu tượng cơ sở cho các hộp thoại tài liệu bảo tàng.
 * Thể hiện Abstraction, Encapsulation, Inheritance và Polymorphism.
 */
public abstract class BaseDocsDialog extends JDialog {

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

    private void initLayout() {
        JPanel mainPanel = new JPanel(new BorderLayout(0, 16));
        mainPanel.setBackground(BG_DARK);
        mainPanel.setBorder(new EmptyBorder(20, 24, 20, 24));

        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createBodyContent(), BorderLayout.CENTER);
        mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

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
            playBtn.setForeground(Color.WHITE);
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
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.setPreferredSize(new Dimension(120, 42));
        closeBtn.addActionListener(e -> dispose());

        footer.add(closeBtn);

        return footer;
    }

    protected abstract JComponent createBodyContent();
    protected abstract String getBadgeText();
    protected abstract String getTitleText();
    protected abstract String getSubtitleText();
    protected abstract Color getAccentColor();
    protected String getGameButtonText() { return null; }
    protected String getGameSceneTarget() { return null; }
    protected Color getGameButtonColor() { return null; }
}