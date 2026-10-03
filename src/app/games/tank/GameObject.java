package app.games.tank;

import java.awt.Graphics;

public abstract class GameObject {
    protected double x, y, angle;
    protected double speed;

    public GameObject(double x, double y, double angle) {
        this.x = x;
        this.y = y;
        this.angle = angle;
    }

    public abstract void draw(Graphics g);
}