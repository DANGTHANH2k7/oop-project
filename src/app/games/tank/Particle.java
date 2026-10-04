package app.games.tank;
import java.awt.*;
import java.util.Random;

public class Particle {
    private double x, y, vx, vy;
    private int life;
    private Color color;
    private int type; // 0: Fire, 1: Smoke

    public Particle(double x, double y) {
        this.x = x; this.y = y;
        Random r = new Random();
        double a = r.nextDouble() * Math.PI * 2;
        double s = r.nextDouble() * 10 + 2;
        this.vx = Math.cos(a) * s;
        this.vy = Math.sin(a) * s;
        this.type = r.nextInt(3) == 0 ? 1 : 0;
        this.life = 40 + r.nextInt(40);
        if (type == 0) this.color = r.nextBoolean() ? Color.RED : Color.ORANGE;
        else this.color = new Color(80, 80, 80); // Grey Smoke
    }

    public void update() {
        x += vx; y += vy;
        vx *= 0.94; vy *= 0.94;
        life--;
    }

    public void draw(Graphics2D g) {
        if (life <= 0) return;
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(255, life * 5)));
        int sz = (type == 0) ? 12 : 18;
        g.fillOval((int)x - sz/2, (int)y - sz/2, sz, sz);
    }
    public boolean isActive() { return life > 0; }
}