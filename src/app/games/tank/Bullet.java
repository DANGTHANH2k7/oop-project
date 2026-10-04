package app.games.tank;
import app.games.common.GameObject;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.util.List;

public class Bullet extends GameObject {
    private double dx, dy;
    private long startTime;
    private int bounces = 0;

    public Bullet(double x, double y, double angle) {
        super(x, y, 8, 8);
        double speed = 7.5;
        this.dx = Math.cos(angle) * speed;
        this.dy = Math.sin(angle) * speed;
        this.startTime = System.currentTimeMillis();
    }

    @Override
    public void update() {
        if (System.currentTimeMillis() - startTime > 10000) active = false; // Tồn tại 10s
        x += dx; y += dy;
    }

    public void checkWallCollision(List<Shape> walls) {
        Rectangle2D b = new Rectangle2D.Double(x - 4, y - 4, 8, 8);
        for (Shape s : walls) {
            if (s.intersects(b)) {
                Rectangle2D r = s.getBounds2D();
                if (x < r.getMinX() || x > r.getMaxX()) dx = -dx; else dy = -dy;
                bounces++;
                if (bounces > 12) active = false;
                break;
            }
        }
    }

    @Override
    public void render(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.fillOval((int)x - 4, (int)y - 4, 8, 8);
    }
}