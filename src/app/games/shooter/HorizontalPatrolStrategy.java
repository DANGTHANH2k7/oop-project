package app.games.shooter;

import java.util.Random;

/**
 * Hành vi di chuyển tuần tra theo phương ngang, đổi hướng ngẫu nhiên và dội ngược khi chạm biên.
 */
public class HorizontalPatrolStrategy implements MovementStrategy {
    private double vx;
    private final double speed;
    private double timeSinceDirectionChange;
    private final int minX;
    private final int maxX;
    private final Random random;

    public HorizontalPatrolStrategy(double speedMultiplier, int minX, int maxX) {
        this(speedMultiplier, minX, maxX, new Random());
    }

    public HorizontalPatrolStrategy(double speedMultiplier, int minX, int maxX, Random random) {
        this.speed = 100 * speedMultiplier;
        this.minX = minX;
        this.maxX = maxX;
        this.random = random;
        this.vx = random.nextBoolean() ? speed : -speed;
        this.timeSinceDirectionChange = 0;
    }

    private void changeDirection() {
        vx = random.nextBoolean() ? speed : -speed;
        timeSinceDirectionChange = 0;
    }

    @Override
    public void update(Target target, double deltaTime) {
        if (target.isHit()) {
            return;
        }

        timeSinceDirectionChange += deltaTime;
        if (timeSinceDirectionChange > 1.0 + random.nextDouble()) {
            changeDirection();
        }

        double currentX = target.getX() + vx * deltaTime;
        if (currentX < minX) {
            currentX = minX;
            vx = Math.abs(vx); // Dội ngược sang phải
        }
        if (currentX > maxX - target.getWidth()) {
            currentX = maxX - target.getWidth();
            vx = -Math.abs(vx); // Dội ngược sang trái
        }

        target.setX(currentX);
    }

    @Override
    public boolean isMovingLeft() {
        return vx < 0;
    }

    public double getVx() {
        return vx;
    }
}
