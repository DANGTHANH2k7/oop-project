package app.dashboard;

public class QuizQuestion {
    private String question;
    private String[] options;
    private int correctIndex;

    public QuizQuestion(String question, String[] options, int correctIndex) {
        this.question = question;
        this.options = options;
        this.correctIndex = correctIndex;
    }

    public String getQuestion() { return question; }
    public String[] getOptions() { return options; }
    public int getCorrectIndex() { return correctIndex; }

    public boolean checkAnswer(int selectedIndex) {
        return selectedIndex == this.correctIndex;
    }
}