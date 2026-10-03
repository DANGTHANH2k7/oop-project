package app.games.tank;

import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;

public class Tank extends GameObject {
    private Color color;
    private double rotationSpeed = Math.toRadians(3.0);
    private List<Bullet> bullets = new ArrayList<>();
    private boolean isAlive = true;

    public Tank(double x, double y, double angle, Color color) {
        super(x, y, angle);
        this.speed = 2.8;
        this.color = color;
    }

    public void move(boolean forward, List<Shape> walls) {
        if (!isAlive) return;
        double d = forward ? speed : -speed * 0.5;
        double nextX = x + Math.cos(angle) * d;
        double nextY = y + Math.sin(angle) * d;

        // Kiểm tra va chạm với hitbox nhỏ hơn để lách tường mượt hơn
        Ellipse2D hitbox = new Ellipse2D.Double(nextX - 11, nextY - 11, 22, 22);
        for (Shape wall : walls) {
            if (wall.intersects(hitbox.getBounds2D())) return;
        }
        x = nextX; y = nextY;
    }

    public void rotate(boolean left) { if (isAlive) angle += left ? -rotationSpeed : rotationSpeed; }

    public void shoot() {
        if (!isAlive || bullets.size() >= 5) return; // Giới hạn 5 viên đạn trên màn hình
        bullets.add(new Bullet(x + Math.cos(angle)*22, y + Math.sin(angle)*22, angle));
    }

    public void updateBullets(List<Shape> walls) {
        bullets.removeIf(b -> !b.isActive());
        for (Bullet b : bullets) b.update(walls);
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        for (Bullet b : bullets) b.draw(g2d);
        if (!isAlive) return;

        AffineTransform old = g2d.getTransform();
        g2d.translate(x, y);
        g2d.rotate(angle);
        
        // Vẽ bóng đổ (Shadow)
        g2d.setColor(new Color(0, 0, 0, 40));
        g2d.fillRoundRect(-13, -10, 30, 24, 6, 6);

        // Thân tank
        g2d.setColor(color);
        g2d.fillRoundRect(-15, -12, 30, 24, 6, 6);
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2.5f));
        g2d.drawRoundRect(-15, -12, 30, 24, 6, 6);
        
        // Nòng súng chi tiết
        g2d.fillRect(4, -4, 18, 8);
        g2d.setColor(color.darker());
        g2d.fillOval(-6, -6, 12, 12); // Tháp pháo tròn
        
        g2d.setTransform(old);
    }

    public List<Bullet> getActiveBullets() { return bullets; }
    public Shape getBounds() { return new Ellipse2D.Double(x - 12, y - 12, 24, 24); }
    public void die() { isAlive = false; }
    public boolean isAlive() { return isAlive; }
}