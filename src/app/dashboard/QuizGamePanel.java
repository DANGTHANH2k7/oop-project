package app.dashboard;

import app.core.Scene;
import app.core.SceneManager;
import java.awt.*;
import java.util.List;
import javax.swing.*;

public class QuizGamePanel extends JPanel implements Scene {
    public static final String SCENE_NAME = "QUIZ_GAME";

    private final QuizManager quizManager;
    private int currentQuestionIndex = 0;

    // UI Components
    private JLabel lblQuestion;
    private JButton[] btnOptions;
    private JLabel lblScore;
    private JLabel lblProgress;

    public QuizGamePanel() {
        this.quizManager = new QuizManager();
        initDefaultQuestions(); // Nạp bộ câu hỏi Xe tăng & Vũ khí

        setLayout(new BorderLayout());
        setBackground(new Color(24, 28, 36));

        initUI();
    }

    private void initDefaultQuestions() {
        quizManager.addQuestion(new QuizQuestion(
            "Xe Tăng 843 húc vào cổng phụ Dinh Độc Lập vào thời gian nào?",
            new String[]{"A. Trưa 30/04/1975", "B. Sáng 01/05/1975", "C. Chiều 29/04/1975", "D. Tối 30/04/1975"},
            0
        ));
        quizManager.addQuestion(new QuizQuestion(
            "Mẫu súng tiểu liên AK-47 do ai thiết kế?",
            new String[]{"A. Eugene Stoner", "B. Mikhail Kalashnikov", "C. Vasily Degtyaryov", "D. Mikhail Tukhachevsky"},
            1
        ));
        quizManager.addQuestion(new QuizQuestion(
            "Xe tăng 843 thuộc chủng loại xe tăng nào?",
            new String[]{"A. T-34", "B. T-54B", "C. M48 Patton", "D. PT-76"},
            1
        ));
        quizManager.addQuestion(new QuizQuestion(
            "Máy vô tuyến 71-B có cự ly liên lạc là khoảng bao nhiêu?", 
        new String[]{"A. 5km - 10km", "B. 10km - 20km", "C. 20km - 50km", "D. >50km"}, 2));
        quizManager.addQuestion(new QuizQuestion(
            "Lựu đạn nổ phá F-1 sẽ phát nổ sau bao nhiêu giây khi rút chốt?", 
        new String[]{"A. 1.2s", "B. 1.2s - 2.2s", "C. 2.2s - 3.2s", "D. >3.2s"}, 2));
    }

    private void initUI() {
        // --- HEADER ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        JButton btnBack = new JButton("⬅ Quay Về Dashboard");
        btnBack.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnBack.setBackground(new Color(52, 73, 94));
        btnBack.setForeground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.addActionListener(e -> SceneManager.getInstance().switchScene(DashboardPanel.SCENE_NAME));

        lblScore = new JLabel("🏆 Điểm: 0", SwingConstants.RIGHT);
        lblScore.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblScore.setForeground(new Color(241, 196, 15));

        headerPanel.add(btnBack, BorderLayout.WEST);
        headerPanel.add(lblScore, BorderLayout.EAST);

        // --- CENTER (CÂU HỎI & ĐÁP ÁN) ---
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(30, 80, 30, 80));

        lblProgress = new JLabel("Câu 1 / 3", SwingConstants.CENTER);
        lblProgress.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblProgress.setForeground(new Color(180, 200, 220));
        lblProgress.setAlignmentX(Component.CENTER_ALIGNMENT);

        lblQuestion = new JLabel("Nội dung câu hỏi...", SwingConstants.CENTER);
        lblQuestion.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblQuestion.setForeground(Color.WHITE);
        lblQuestion.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(lblProgress);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(lblQuestion);
        centerPanel.add(Box.createVerticalStrut(30));

        // Khung 4 đáp án
        JPanel optionsGrid = new JPanel(new GridLayout(2, 2, 15, 15));
        optionsGrid.setOpaque(false);
        btnOptions = new JButton[4];

        for (int i = 0; i < 4; i++) {
            final int optionIndex = i;
            btnOptions[i] = new JButton("Đáp án " + i);
            btnOptions[i].setFont(new Font("SansSerif", Font.PLAIN, 16));
            btnOptions[i].setBackground(new Color(45, 52, 65));
            btnOptions[i].setForeground(Color.WHITE);
            btnOptions[i].setFocusPainted(false);
            btnOptions[i].setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnOptions[i].addActionListener(e -> handleAnswer(optionIndex));
            optionsGrid.add(btnOptions[i]);
        }

        centerPanel.add(optionsGrid);

        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
    }

    private void loadQuestion(int index) {
        List<QuizQuestion> questions = quizManager.getQuestions();
        if (index >= questions.size()) {
            // Thông báo hoàn thành với tone màu Vàng Hoàng Gia giống DashboardPanel
            showCustomDialog(
                "🎉 HOÀN THÀNH THỬ THÁCH", 
                "Chúc mừng bạn đã hoàn thành bài thi Quiz!<br>Tổng điểm: <b style='color:#f1c40f;'>" + quizManager.getTotalScore() + " điểm</b>", 
                new Color(229, 169, 60), 
                new Color(211, 84, 0)
            );

            SceneManager.getInstance().switchScene(DashboardPanel.SCENE_NAME);
            return;
        }

        QuizQuestion q = questions.get(index);
        lblProgress.setText("Câu " + (index + 1) + " / " + questions.size());
        lblQuestion.setText("<html><div style='text-align: center;'>" + q.getQuestion() + "</div></html>");

        String[] opts = q.getOptions();
        for (int i = 0; i < 4; i++) {
            if (i < opts.length) {
                btnOptions[i].setText(opts[i]);
                btnOptions[i].setVisible(true);
            } else {
                btnOptions[i].setVisible(false);
            }
        }
    }

    private void handleAnswer(int selectedIndex) {
        QuizQuestion q = quizManager.getQuestions().get(currentQuestionIndex);
        if (q.checkAnswer(selectedIndex)) {
            quizManager.addScore(10);
            lblScore.setText("🏆 Điểm: " + quizManager.getTotalScore());

            // Thông báo kết quả Đúng
            showCustomDialog(
                "✅ CHÍNH XÁC!", 
                "Bạn nhận được <b style='color:#f1c40f;'>+10 điểm</b>", 
                new Color(46, 204, 113), 
                new Color(39, 174, 96)
            );
        } else {
            // Thông báo kết quả Sai
            showCustomDialog(
                "❌ CHƯA CHÍNH XÁC!", 
                "Rất tiếc, câu trả lời của bạn chưa đúng.", 
                new Color(231, 76, 60), 
                new Color(192, 57, 43)
            );
        }

        currentQuestionIndex++;
        loadQuestion(currentQuestionIndex);
    }

    /**
     * Hộp thoại thông báo tùy chỉnh đồng bộ style với DashboardPanel
     */
    private void showCustomDialog(String title, String message, Color borderColor, Color btnColor) {
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog((Frame) parentWindow, title, true);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));

        JPanel contentPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Nền tối đồng bộ Dashboard (20, 24, 33)
                g2d.setColor(new Color(20, 24, 33, 245));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

                // Viền màu bo tròn
                g2d.setColor(borderColor);
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 16, 16);
            }
        };
        contentPanel.setLayout(new BorderLayout(15, 15));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        contentPanel.setOpaque(false);

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitle.setForeground(borderColor);

        JLabel lblMsg = new JLabel("<html><div style='text-align: center; width: 220px;'>" + message + "</div></html>", SwingConstants.CENTER);
        lblMsg.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblMsg.setForeground(Color.WHITE);

        JPanel textPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        textPanel.setOpaque(false);
        textPanel.add(lblTitle);
        textPanel.add(lblMsg);

        JButton btnOk = new JButton("ĐÃ HIỂU");
        btnOk.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnOk.setForeground(Color.WHITE);
        btnOk.setBackground(btnColor);
        btnOk.setFocusPainted(false);
        btnOk.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnOk.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        btnOk.addActionListener(e -> dialog.dispose());

        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);
        btnPanel.add(btnOk);

        contentPanel.add(textPanel, BorderLayout.CENTER);
        contentPanel.add(btnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(contentPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // --- INTERFACE SCENE IMPLEMENTATION ---
    @Override
    public String getSceneName() { return SCENE_NAME; }

    @Override
    public JPanel getPanel() { return this; }

    @Override
    public void onEnter() {
        currentQuestionIndex = 0;
        quizManager.resetScore();
        lblScore.setText("🏆 Điểm: 0");
        loadQuestion(currentQuestionIndex);
    }

    @Override
    public void onExit() {}
}