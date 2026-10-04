package app.games.tank;
import app.games.common.GameObject;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;

public class Tank extends GameObject {
    private Color color;
    private double speed = 3.2;
    private boolean shielded = false;
    private long effectEnd = 0;
    private List<Bullet> bullets = new ArrayList<>();
    private boolean alive = true;

    public Tank(double x, double y, double angle, Color color) {
        super(x, y, 30, 24);
        this.angle = angle; this.color = color;
    }

    // TÊN HÀM CHUẨN ĐỂ ĐỒNG BỘ
    public void activateEffect(String type) {
        this.effectEnd = System.currentTimeMillis() + 10000; // 10 giây
        if (type.equals("SPEED")) this.speed = 5.8;
        if (type.equals("SHIELD")) this.shielded = true;
    }

    public boolean isShielded() { return shielded; }
    public boolean isAlive() { return alive; }

    @Override
    public void update() {
        if (System.currentTimeMillis() > effectEnd) {
            this.speed = 3.2;
            this.shielded = false;
        }
        bullets.removeIf(b -> !b.isActive());
        for (Bullet b : bullets) b.update();
    }

    public void move(boolean forward, List<Shape> walls) {
        if (!alive) return;
        double d = forward ? speed : -speed * 0.6;
        double nx = x + Math.cos(angle) * d;
        double ny = y + Math.sin(angle) * d;
        Rectangle nextHitbox = new Rectangle((int)nx - 15, (int)ny - 12, 30, 24);
        if (!CollisionManager.isCollidingWithWalls(nextHitbox, walls)) {
            this.x = nx; this.y = ny;
        }
    }

    public void rotate(boolean left) { if (alive) angle += left ? -0.065 : 0.065; }
    public void shoot() { if (alive && bullets.size() < 5) bullets.add(new Bullet(x, y, angle)); }

    @Override
    public void render(Graphics2D g) {
        bullets.forEach(b -> b.render(g));
        if (!alive) return;
        AffineTransform old = g.getTransform();
        g.translate(x, y); g.rotate(angle);
        g.setColor(color); g.fillRoundRect(-15, -12, 30, 24, 6, 6);
        g.setColor(Color.BLACK); g.setStroke(new BasicStroke(2));
        g.drawRoundRect(-15, -12, 30, 24, 6, 6);
        g.fillRect(5, -3, 20, 6); // Nòng súng
        if (shielded) {
            g.setColor(new Color(0, 190, 255, 130));
            g.setStroke(new BasicStroke(3));
            g.drawOval(-25, -25, 50, 50);
        }
        g.setTransform(old);
    }

    public void die() { if (!shielded) alive = false; }
    public List<Bullet> getBullets() { return bullets; }
}