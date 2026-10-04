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
        super(x, y, 32, 26);
        this.angle = angle; this.color = color;
    }

    public void activateEffect(String type) {
        effectEnd = System.currentTimeMillis() + 10000;
        if (type.equals("SPEED")) speed = 6.0;
        if (type.equals("SHIELD")) shielded = true;
    }

    @Override
    public void update() {
        if (System.currentTimeMillis() > effectEnd) { speed = 3.2; shielded = false; }
        bullets.removeIf(b -> !b.isActive());
        for (Bullet b : bullets) b.update();
    }

    public void move(boolean fwd, List<Shape> walls) {
        if (!alive) return;
        double d = fwd ? speed : -speed * 0.6;
        double nx = x + Math.cos(angle) * d, ny = y + Math.sin(angle) * d;
        if (!CollisionManager.isCollidingWithWalls(new Rectangle((int)nx-16, (int)ny-13, 32, 26), walls)) {
            x = nx; y = ny;
        }
    }

    public void rotate(boolean left) { if (alive) angle += left ? -0.06 : 0.06; }

    public void shoot() {
        // Bắn loạt 3 viên (Burst) cách nhau một khoảng nhỏ
        if (alive && bullets.size() < 6) {
            bullets.add(new Bullet(x + Math.cos(angle)*25, y + Math.sin(angle)*25, angle));
            bullets.add(new Bullet(x + Math.cos(angle)*25, y + Math.sin(angle)*25, angle - 0.1));
            bullets.add(new Bullet(x + Math.cos(angle)*25, y + Math.sin(angle)*25, angle + 0.1));
        }
    }

    @Override
    public void render(Graphics2D g) {
        bullets.forEach(b -> b.render(g));
        if (!alive) return;
        AffineTransform old = g.getTransform();
        g.translate(x, y); g.rotate(angle);
        g.setColor(color); g.fillRoundRect(-16, -13, 32, 26, 8, 8);
        g.setColor(Color.BLACK); g.setStroke(new BasicStroke(2));
        g.drawRoundRect(-16, -13, 32, 26, 8, 8);
        g.fillRect(4, -4, 22, 8);
        if (shielded) {
            g.setColor(new Color(0, 180, 255, 120));
            g.drawOval(-25, -25, 50, 50);
        }
        g.setTransform(old);
    }
    public void die() { if (!shielded) alive = false; }
    public boolean isAlive() { return alive; }
    public boolean isShielded() { return shielded; }
    public List<Bullet> getBullets() { return bullets; }
}