package app.games.tank;
import java.awt.*;
import java.util.Random;

public class Particle {
    private double x, y, vx, vy;
    private int life = 60;
    private Color color;

    public Particle(double x, double y) {
        this.x = x; this.y = y;
        Random r = new Random();
        double a = r.nextDouble() * Math.PI * 2;
        double s = r.nextDouble() * 7 + 3;
        this.vx = Math.cos(a) * s; this.vy = Math.sin(a) * s;
        this.color = r.nextBoolean() ? Color.RED : Color.ORANGE;
    }
    public void update() { x += vx; y += vy; vx *= 0.95; vy *= 0.95; life--; }
    public void draw(Graphics2D g) {
        if (life <= 0) return;
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), life * 4));
        g.fillOval((int)x, (int)y, 10, 10);
    }
    public boolean isActive() { return life > 0; }
}