package app.games.tank;
import app.games.common.GameObject;
import java.awt.*;

public abstract class PowerUp extends GameObject {
    protected String type;
    protected long spawnTime;

    public PowerUp(double x, double y, String type) {
        super(x, y, 35, 35);
        this.type = type;
        this.spawnTime = System.currentTimeMillis();
    }

    @Override
    public void update() {
        if (System.currentTimeMillis() - spawnTime > 20000) active = false;
    }

    public abstract void apply(Tank t);

    protected void drawShieldIcon(Graphics2D g, int x, int y) {
        g.setColor(new Color(0, 150, 255));
        int[] px = {x, x+12, x+12, x, x-12, x-12};
        int[] py = {y-15, y-6, y+9, y+15, y+9, y-6};
        g.fillPolygon(px, py, 6);
        g.setColor(Color.WHITE); g.drawPolygon(px, py, 6);
    }

    protected void drawLightningIcon(Graphics2D g, int x, int y) {
        g.setColor(Color.YELLOW);
        int[] px = {x+5, x-5, x, x-5, x+5, x};
        int[] py = {y-15, y, y, y+15, y, y};
        g.fillPolygon(px, py, 6);
    }

    protected void drawBombIcon(Graphics2D g, int x, int y) {
        g.setColor(Color.BLACK);
        g.fillOval(x-10, y-10, 20, 20);
        g.setColor(Color.RED);
        g.setStroke(new BasicStroke(2));
        g.drawLine(x, y-10, x+8, y-18);
        g.fillOval(x+6, y-20, 6, 6);
    }
}