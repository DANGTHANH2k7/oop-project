package app.games.tank;
import java.awt.*;

public class SpeedPowerUp extends PowerUp {
    public SpeedPowerUp(double x, double y) { super(x, y, "SPEED"); }
    @Override public void apply(Tank t) { t.activateEffect("SPEED"); }
    @Override
    public void render(Graphics2D g) {
        g.setColor(new Color(0, 255, 255));
        g.fillOval((int)x-12, (int)y-12, 24, 24);
        g.setColor(Color.WHITE);
        g.drawOval((int)x-12, (int)y-12, 24, 24);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("S", (int)x-4, (int)y+5);
    }
}