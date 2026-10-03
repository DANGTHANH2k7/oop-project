package app.games.tank;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.util.List;

public class Bullet extends GameObject {
    private double dx, dy;
    private long spawnTime;
    private int bounces = 0;
    private boolean active = true;

    public Bullet(double x, double y, double angle) {
        super(x, y, angle);
        this.speed = GameConfig.BULLET_SPEED;
        this.dx = Math.cos(angle) * speed;
        this.dy = Math.sin(angle) * speed;
        this.spawnTime = System.currentTimeMillis();
    }

    // Đổi tham số thành List<Shape> để nhận được cả kim cương và tường
    public void update(List<Shape> walls) {
        if (System.currentTimeMillis() - spawnTime > 10000) { active = false; return; }

        double nextX = x + dx;
        double nextY = y + dy;
        Rectangle2D bulletBounds = new Rectangle2D.Double(nextX - 3, nextY - 3, 6, 6);

        for (Shape wall : walls) {
            if (wall.intersects(bulletBounds)) {
                // Logic phản xạ dựa trên Bounding Box của vật cản
                Rectangle2D b = wall.getBounds2D();
                if (x <= b.getMinX() || x >= b.getMaxX()) {
                    dx = -dx;
                } else {
                    dy = -dy;
                }
                bounces++;
                if (bounces > GameConfig.MAX_BOUNCES) active = false;
                break;
            }
        }
        x += dx;
        y += dy;
    }

    @Override
    public void draw(Graphics g) {
        g.setColor(Color.BLACK);
        g.fillOval((int)x - 3, (int)y - 3, 6, 6);
    }

    public boolean isActive() { return active; }
    public Rectangle2D getBounds2D() { return new Rectangle2D.Double(x - 3, y - 3, 6, 6); }
}