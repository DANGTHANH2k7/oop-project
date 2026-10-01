package app.games.common;

import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Lớp trừu tượng cơ sở đại diện cho mọi thực thể (Entity) trong game.
 * Áp dụng tính đóng gói (Encapsulation) và kế thừa (Inheritance).
 */
public abstract class GameObject {
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    protected boolean active = true;

    public GameObject(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * Cập nhật logic trạng thái của đối tượng mỗi tick game loop.
     */
    public abstract void update();

    /**
     * Vẽ đối tượng lên canvas đồ họa.
     */
    public abstract void render(Graphics2D g);

    /**
     * Hộp va chạm AABB hình chữ nhật.
     */
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    /**
     * Kiểm tra va chạm với một đối tượng game khác.
     */
    public boolean collidesWith(GameObject other) {
        if (!this.active || !other.active) {
            return false;
        }
        return this.getBounds().intersects(other.getBounds());
    }

    // Getters and Setters
    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
