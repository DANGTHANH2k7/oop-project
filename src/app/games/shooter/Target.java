package app.games.shooter;

import java.awt.Color;
import java.awt.Graphics2D;

public abstract class Target {
    private double x, y;
    private int width, height;
    private int maxHp;
    private int currentHp;
    private boolean isHit;
    private MovementStrategy movementStrategy;

    public Target(double x, double y, int width, int height) {
        this(x, y, width, height, 100, new StaticMovementStrategy());
    }

    public Target(double x, double y, int width, int height, int maxHp) {
        this(x, y, width, height, maxHp, new StaticMovementStrategy());
    }

    public Target(double x, double y, int width, int height, int maxHp, MovementStrategy movementStrategy) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.isHit = false;
        this.movementStrategy = movementStrategy != null ? movementStrategy : new StaticMovementStrategy();
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public MovementStrategy getMovementStrategy() {
        return movementStrategy;
    }

    public void setMovementStrategy(MovementStrategy movementStrategy) {
        this.movementStrategy = movementStrategy != null ? movementStrategy : new StaticMovementStrategy();
    }

    public void update(double deltaTime) {
        if (movementStrategy != null) {
            movementStrategy.update(this, deltaTime);
        }
    }

    public abstract int getScore();

    // Yêu cầu lớp con cung cấp tên ảnh theo trạng thái hiện tại
    protected abstract String getCurrentImageName();

    public void render(Graphics2D g, Camera camera) {
        int screenX = (int) x - camera.getOffsetX();
        int screenY = (int) y - camera.getOffsetY();
        
        String imgName = getCurrentImageName();
        java.awt.Image img = ShooterAssetManager.getImage(imgName);
        if (img != null) {
            // Vẽ toàn bộ ảnh theo kích thước cố định width, height
            g.drawImage(img, screenX, screenY, width, height, null);
        } else {
            // Fallback
            if (isHit) {
                g.setColor(Color.GRAY);
            } else {
                g.setColor(Color.RED);
            }
            g.fillRect(screenX, screenY, width, height);
        }

        // Vẽ thanh máu ngay phía trên đầu mục tiêu
        renderHealthBar(g, screenX, screenY);
    }

    private void renderHealthBar(Graphics2D g, int screenX, int screenY) {
        int barHeight = 6;
        int barWidth = width;
        int barX = screenX;
        int barY = screenY - 10;

        // 1. Nền màu đỏ bao phủ toàn bộ thanh máu (biểu thị máu đã mất / khi chết)
        g.setColor(new Color(231, 76, 60)); // Màu đỏ
        g.fillRect(barX, barY, barWidth, barHeight);

        // 2. Máu xanh lá cây đè lên từ bên trái tương ứng phần máu còn lại
        double hpPercent = (double) currentHp / maxHp;
        int greenWidth = (int) Math.round(barWidth * hpPercent);
        if (greenWidth > 0) {
            g.setColor(new Color(46, 204, 113)); // Màu xanh lá cây
            g.fillRect(barX, barY, greenWidth, barHeight);
        }

        // 3. Viền đen bao bọc thanh máu
        g.setColor(new Color(0, 0, 0, 220));
        g.drawRect(barX, barY, barWidth, barHeight);
    }

    /**
     * Nhận sát thương từ phát bắn.
     * @param damage Lượng sát thương gây ra
     * @return true nếu phát bắn này kết liễu mục tiêu (HP về 0)
     */
    public boolean takeDamage(int damage) {
        if (isHit) return false;
        currentHp = Math.max(0, currentHp - damage);
        if (currentHp <= 0) {
            hit();
            return true;
        }
        return false;
    }

    public void hit() {
        this.isHit = true;
    }

    public boolean isHit() {
        return isHit;
    }

    /**
     * Kiểm tra xem tọa độ trong thế giới (World Space) có nằm trong mục tiêu không.
     * Tách biệt hoàn toàn Model khỏi Camera và Screen Space.
     */
    public boolean contains(double worldX, double worldY) {
        if (isHit) return false;
        return worldX >= x && worldX <= x + width &&
               worldY >= y && worldY <= y + height;
    }

    /**
     * @deprecated Sử dụng contains(worldX, worldY) kết hợp Camera.toWorldX / Camera.toWorldY để bảo đảm phân tách ranh giới Model-View.
     */
    @Deprecated
    public boolean checkHit(int screenTargetX, int screenTargetY, Camera camera) {
        if (isHit) return false;
        return contains(camera.toWorldX(screenTargetX), camera.toWorldY(screenTargetY));
    }
}
