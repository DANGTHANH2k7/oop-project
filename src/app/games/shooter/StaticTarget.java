package app.games.shooter;

import java.awt.Color;
import java.awt.Graphics2D;

public class StaticTarget extends Target {
    public StaticTarget(double x, double y) {
        this(x, y, 85, 170);
    }

    public StaticTarget(double x, double y, int width, int height) {
        super(x, y, width, height, 100, new StaticMovementStrategy());
    }

    @Override
    public int getScore() {
        return 10;
    }

    @Override
    protected String getCurrentImageName() {
        return isHit() ? "dead_soldier_standing.png" : "soldier_standing.png";
    }
}
