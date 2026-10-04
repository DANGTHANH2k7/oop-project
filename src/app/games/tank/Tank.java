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
    private long lastShotTime = 0;

    public Tank(double x, double y, double angle, Color color) {
        super(x, y, 32, 26);
        this.angle = angle; this.color = color;
    }

    public void activateEffect(String type) {
        effectEnd = System.currentTimeMillis() + 10000;
        if (type.equals("SPEED")) speed = 6.2;
        if (type.equals("SHIELD")) shielded = true;
    }

    @Override
    public void update() {
        if (System.currentTimeMillis() > effectEnd) { speed = 3.2; shielded = false; }
        bullets.removeIf(b -> !b.isActive());
        for (Bullet b : bullets) b.update();
    }

    public void move(boolean up, boolean down, boolean left, boolean right, List<Shape> walls) {
        if (!alive) return;
        if (left) angle -= 0.07;
        if (right) angle += 0.07;
        if (up || down) {
            double d = up ? speed : -speed * 0.6;
            double nx = x + Math.cos(angle) * d;
            double ny = y + Math.sin(angle) * d;
            // Hitbox thu nhỏ một chút để mượt hơn
            Rectangle nextHitbox = new Rectangle((int)nx - 14, (int)ny - 12, 28, 24);
            if (!CollisionManager.isCollidingWithWalls(nextHitbox, walls)) { x = nx; y = ny; }
        }
    }

    public void shoot() {
        long now = System.currentTimeMillis();
        if (alive && now - lastShotTime > 800) { // Delay giữa các loạt bắn
            // Bắn 3 viên hình quạt
            double spread = 0.15;
            // QUAN TRỌNG: Spawn đạn tại nòng súng (offset 35px) để không tự nổ
            bullets.add(new Bullet(x + Math.cos(angle)*35, y + Math.sin(angle)*35, angle));
            bullets.add(new Bullet(x + Math.cos(angle-spread)*35, y + Math.sin(angle-spread)*35, angle - spread));
            bullets.add(new Bullet(x + Math.cos(angle+spread)*35, y + Math.sin(angle+spread)*35, angle + spread));
            lastShotTime = now;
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
        g.fillRect(4, -4, 22, 8); // Nòng súng
        if (shielded) {
            g.setColor(new Color(0, 190, 255, 130));
            g.setStroke(new BasicStroke(3));
            g.drawOval(-26, -26, 52, 52);
        }
        g.setTransform(old);
    }
    public void die() { if (!shielded) alive = false; }
    public boolean isAlive() { return alive; }
    public boolean isShielded() { return shielded; }
    public List<Bullet> getBullets() { return bullets; }
}