package app.games.tank;

public class GameConfig {
    public enum Difficulty { EASY, MEDIUM, HARD }
    public static int BULLET_SPEED = 6;
    public static int MAX_BOUNCES = 12; // Tăng số lần nảy đạn
    public static long BULLET_LIFETIME = 20000; // Tăng lên 20 giây

    public static void setDifficulty(Difficulty diff) {
        switch (diff) {
            case EASY -> { BULLET_SPEED = 5; MAX_BOUNCES = 8; }
            case MEDIUM -> { BULLET_SPEED = 6; MAX_BOUNCES = 12; }
            case HARD -> { BULLET_SPEED = 8; MAX_BOUNCES = 16; }
        }
    }
}