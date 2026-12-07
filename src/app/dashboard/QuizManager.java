package app.dashboard;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class QuizManager {
    private List<QuizQuestion> questions;
    private int totalScore;

    public QuizManager() {
        this.questions = new ArrayList<>();
        this.totalScore = 0;
    }
    public List<QuizQuestion> getQuestions() { 
        return questions; 
    }

    public void addScore(int points) { 
        this.totalScore += points; 
    }

    public void resetScore() { 
        this.totalScore = 0; 
    }
    public void addQuestion(QuizQuestion q) {
        questions.add(q);
    }

    // Hiển thị Hộp thoại Quiz trắc nghiệm
    public void showQuizDialog(Component parent, QuizQuestion question) {
        JDialog quizDialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(parent), "Câu Hỏi Ôn Tập Lịch Sử", true);
        quizDialog.setSize(480, 320);
        quizDialog.setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(52, 73, 94));

        JLabel qLbl = new JLabel("<html><b>Câu hỏi:</b> " + question.getQuestion() + "</html>");
        qLbl.setFont(new Font("Arial", Font.PLAIN, 15));
        qLbl.setForeground(Color.WHITE);

        String[] options = question.getOptions();
        JPanel optionsPanel = new JPanel(new GridLayout(options.length, 1, 8, 8));
        optionsPanel.setOpaque(false);

        ButtonGroup group = new ButtonGroup();
        JRadioButton[] radioButtons = new JRadioButton[options.length];

        for (int i = 0; i < options.length; i++) {
            radioButtons[i] = new JRadioButton(options[i]);
            radioButtons[i].setForeground(Color.WHITE);
            radioButtons[i].setOpaque(false);
            radioButtons[i].setFont(new Font("Arial", Font.PLAIN, 13));
            group.add(radioButtons[i]);
            optionsPanel.add(radioButtons[i]);
        }

        JButton btnSubmit = new JButton("Nộp Bài");
        btnSubmit.setBackground(new Color(230, 126, 34));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFont(new Font("Arial", Font.BOLD, 14));

        btnSubmit.addActionListener(e -> {
            int selected = -1;
            for (int i = 0; i < radioButtons.length; i++) {
                if (radioButtons[i].isSelected()) {
                    selected = i;
                    break;
                }
            }

            if (selected == -1) {
                JOptionPane.showMessageDialog(quizDialog, "Vui lòng chọn 1 đáp án!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            } else if (question.checkAnswer(selected)) {
                totalScore += 10;
                JOptionPane.showMessageDialog(quizDialog, "🎉 Chính xác! Bạn cộng thêm 10 điểm. Tổng điểm: " + totalScore, "Kết quả", JOptionPane.INFORMATION_MESSAGE);
                quizDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(quizDialog, "❌ Rất tiếc, đáp án chưa đúng. Hãy thử lại!", "Kết quả", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(qLbl, BorderLayout.NORTH);
        panel.add(optionsPanel, BorderLayout.CENTER);
        panel.add(btnSubmit, BorderLayout.SOUTH);

        quizDialog.add(panel);
        quizDialog.setVisible(true);
    }

    public int getTotalScore() {
        return totalScore;
    }
}
