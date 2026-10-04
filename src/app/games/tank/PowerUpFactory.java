package app.games.tank;
import java.awt.*;
import java.util.Random;

public class PowerUpFactory {
    public static PowerUp create(int x, int y) {
        Random r = new Random();
        if (r.nextBoolean()) {
            // Sử dụng anonymous class để nhanh và gọn, gọi đúng activateEffect
            return new PowerUp(x, y, "SPEED") {
                @Override public void apply(Tank t) { t.activateEffect("SPEED"); }
                @Override public void render(Graphics2D g) {
                    g.setColor(new Color(0, 255, 255));
                    g.fillOval((int)x-12, (int)y-12, 24, 24);
                    g.setColor(Color.WHITE); g.drawOval((int)x-12, (int)y-12, 24, 24);
                    g.drawString("S", (int)x-4, (int)y+5);
                }
            };
        } else {
            return new PowerUp(x, y, "SHIELD") {
                @Override public void apply(Tank t) { t.activateEffect("SHIELD"); }
                @Override public void render(Graphics2D g) {
                    g.setColor(new Color(50, 100, 255));
                    g.fillRoundRect((int)x-12, (int)y-12, 24, 24, 5, 5);
                    g.setColor(Color.WHITE); g.drawRoundRect((int)x-12, (int)y-12, 24, 24, 5, 5);
                    g.drawString("G", (int)x-4, (int)y+5);
                }
            };
        }
    }
}