package app.games.common;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public abstract class GameObject {
    protected double x, y, angle;
    protected int width, height;
    protected boolean active = true;

    public GameObject(double x, double y, int width, int height) {
        this.x = x; this.y = y;
        this.width = width; this.height = height;
    }

    public void update() {}
    public abstract void render(Graphics2D g2d);

    public Rectangle getBounds() {
        return new Rectangle((int)(x - width/2), (int)(y - height/2), width, height);
    }
    public double getX() { return x; }
    public double getY() { return y; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}