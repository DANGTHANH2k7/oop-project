package app.dashboard;

import javax.swing.*;
import java.awt.*;

public abstract class BaseDocsDialog extends JDialog {
    protected static final Color BG_DARK = new Color(30, 30, 30);
    protected static final Color CARD_BG = new Color(45, 45, 45);

    public BaseDocsDialog(Frame parent, String title, int width, int height) {
        super(parent, title, true);
        setSize(width, height);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_DARK);
        
        initLayout();
    }

    private void initLayout() {
        add(createHeader(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }

    protected abstract JComponent createBody(); // Phương thức trừu tượng
    
    private JPanel createHeader() {
        JPanel p = new JPanel();
        p.setBackground(CARD_BG);
        p.add(new JLabel("HỒ SƠ TÀI LIỆU KỸ THUẬT"));
        return p;
    }

    private JPanel createFooter() {
        JPanel p = new JPanel();
        p.setBackground(CARD_BG);
        JButton btnClose = new JButton("ĐÓNG [ESC]");
        btnClose.addActionListener(e -> dispose());
        p.add(btnClose);
        return p;
    }
}