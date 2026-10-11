package app.games.shooter;

public enum Difficulty {
    EASY(5, 1.0, 40),
    MEDIUM(8, 1.5, 30),
    HARD(12, 2.2, 20);
    
    private final int targetCount;
    private final double speedMultiplier;
    private final int timeLimitSeconds;
    
    Difficulty(int targetCount, double speedMultiplier, int timeLimitSeconds) {
        this.targetCount = targetCount;
        this.speedMultiplier = speedMultiplier;
        this.timeLimitSeconds = timeLimitSeconds;
    }

    public int getTargetCount() {
        return targetCount;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public int getTimeLimitSeconds() {
        return timeLimitSeconds;
    }
}
