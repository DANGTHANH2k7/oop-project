package app.games.tank;

import java.awt.*;
import java.util.Random;

public class Particle {
    double x, y, vx, vy;
    int life;
    Color color;
    int size;

    public Particle(double x, double y, Color baseColor) {
        this.x = x;
        this.y = y;
        Random r = new Random();
        this.vx = (r.nextDouble() - 0.5) * 16; // Nổ cực mạnh
        this.vy = (r.nextDouble() - 0.5) * 16;
        this.life = 30 + r.nextInt(30);
        this.size = 5 + r.nextInt(8);
        
        int rng = r.nextInt(3);
        if (rng == 0) this.color = new Color(255, 69, 0); // Đỏ cam lửa
        else if (rng == 1) this.color = new Color(255, 140, 0); // Cam đậm
        else this.color = new Color(255, 215, 0); // Vàng lửa
    }

    public void update() {
        x += vx; y += vy;
        vx *= 0.94; vy *= 0.94;
        life--;
    }

    public void draw(Graphics2D g2d) {
        if (life <= 0) return;
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(255, life * 8)));
        g2d.fillOval((int)x, (int)y, size, size);
    }
}