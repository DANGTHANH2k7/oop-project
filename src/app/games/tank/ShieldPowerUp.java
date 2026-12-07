package app.games.tank;
import java.awt.*;

public class ShieldPowerUp extends PowerUp {
    public ShieldPowerUp(double x, double y) { super(x, y, "SHIELD"); }
    @Override public void apply(Tank t) { t.activateEffect("SHIELD"); }
    @Override
    public void render(Graphics2D g) {
        g.setColor(new Color(50, 100, 255));
        g.fillRoundRect((int)x-12, (int)y-12, 24, 24, 5, 5);
        g.setColor(Color.WHITE);
        g.drawRoundRect((int)x-12, (int)y-12, 24, 24, 5, 5);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("G", (int)x-4, (int)y+5);
    }
}