package app.games.shooter;

public class Reward {
    private final String name;
    private final int score;

    public Reward(String name, int score) {
        this.name = name;
        this.score = score;
    }
    
    public String getName() {
        return name;
    }
    
    public int getScore() {
        return score;
    }
    
    @Override
    public String toString() {
        return "Reward: " + name + " (Score: " + score + ")";
    }
}
