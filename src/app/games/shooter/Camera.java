package app.games.shooter;

public class Camera {
    private double offsetX;
    private double offsetY;
    private final int viewportWidth;
    private final int viewportHeight;
    private final int worldWidth;
    private final int worldHeight;

    public Camera(int viewportWidth, int viewportHeight, int worldWidth, int worldHeight) {
        this.viewportWidth = viewportWidth;
        this.viewportHeight = viewportHeight;
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;

        // Start in the center of the world
        this.offsetX = (worldWidth - viewportWidth) / 2.0;
        this.offsetY = (worldHeight - viewportHeight);
    }

    public void move(double dx, double dy) {
        offsetX += dx;
        offsetY += dy;

        // Clamp camera within world bounds
        if (offsetX < 0)
            offsetX = 0;
        if (offsetY < 0)
            offsetY = 0;
        if (offsetX > worldWidth - viewportWidth)
            offsetX = worldWidth - viewportWidth;
        if (offsetY > worldHeight - viewportHeight)
            offsetY = worldHeight - viewportHeight;
    }

    public int getOffsetX() {
        return (int) offsetX;
    }

    public int getOffsetY() {
        return (int) offsetY;
    }

    /**
     * Chuyển đổi tọa độ X trên màn hình (Screen Space) sang tọa độ thế giới (World Space).
     */
    public double toWorldX(int screenX) {
        return screenX + offsetX;
    }

    /**
     * Chuyển đổi tọa độ Y trên màn hình (Screen Space) sang tọa độ thế giới (World Space).
     */
    public double toWorldY(int screenY) {
        return screenY + offsetY;
    }
}
