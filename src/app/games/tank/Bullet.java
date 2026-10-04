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
        if (System.currentTimeMillis() - startTime > 10000) active = false;
        x += dx;
        y += dy;
    }

    public void checkWallCollision(List<Shape> walls) {
        Rectangle2D bulletBounds = new Rectangle2D.Double(x - 4, y - 4, 8, 8);
        for (Shape wall : walls) {
            if (wall.intersects(bulletBounds)) {
                Rectangle2D wb = wall.getBounds2D();
                // Kiểm tra va chạm cạnh nào để đổi hướng vector
                double overlapLeft = (x + 4) - wb.getMinX();
                double overlapRight = wb.getMaxX() - (x - 4);
                double overlapTop = (y + 4) - wb.getMinY();
                double overlapBottom = wb.getMaxY() - (y - 4);

                double minOverlap = Math.min(Math.min(overlapLeft, overlapRight), Math.min(overlapTop, overlapBottom));

                if (minOverlap == overlapLeft || minOverlap == overlapRight) dx = -dx;
                else dy = -dy;

                bounces++;
                if (bounces > 15) active = false;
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