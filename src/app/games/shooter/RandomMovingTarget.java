package app.games.shooter;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Random;

public class RandomMovingTarget extends Target {
    public RandomMovingTarget(double x, double y, double speedMultiplier, int minX, int maxX, int minY, int maxY) {
        this(x, y, 85, 170, speedMultiplier, minX, maxX, minY, maxY);
    }

    public RandomMovingTarget(double x, double y, int width, int height, double speedMultiplier, int minX, int maxX, int minY, int maxY) {
        super(x, y, width, height, 100, new HorizontalPatrolStrategy(speedMultiplier, minX, maxX));
    }

    @Override
    public int getScore() {
        return 15;
    }

    @Override
    protected String getCurrentImageName() {
        boolean movingLeft = getMovementStrategy().isMovingLeft();
        if (isHit()) {
            return movingLeft ? "dead_soldier_left.png" : "dead_soldier_right.png";
        } else {
            return movingLeft ? "soldier_movingleft.png" : "soldier_movingright.png";
        }
    }
}
