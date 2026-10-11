package app.games.shooter;

import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.geom.AffineTransform;

/**
 * Đại diện cho vũ khí (Súng) trong minigame bắn súng.
 * Đóng gói toàn bộ thông số hình ảnh, tọa độ vẽ, góc xoay và hiệu ứng nổ súng.
 */
public class Weapon {
    private final String name;
    private final String normalImageName;
    private final String shootingImageName;
    private final int drawWidth;
    private final int offsetX;
    private final int offsetY;
    private final double rotationDeg;
    private final double pivotXRatio;
    private final double pivotYRatio;
    private final double fireDuration;
    private final int damage;
    private final int maxAmmo;
    private int currentAmmo;

    private boolean isFiring;
    private double timeSinceFired;

    public Weapon(String name, String normalImageName, String shootingImageName,
            int drawWidth, int offsetX, int offsetY,
            double rotationDeg, double pivotXRatio, double pivotYRatio, double fireDuration,
            int damage, int maxAmmo) {
        this.name = name;
        this.normalImageName = normalImageName;
        this.shootingImageName = shootingImageName;
        this.drawWidth = drawWidth;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.rotationDeg = rotationDeg;
        this.pivotXRatio = pivotXRatio;
        this.pivotYRatio = pivotYRatio;
        this.fireDuration = fireDuration;
        this.damage = damage;
        this.maxAmmo = maxAmmo;
        this.currentAmmo = maxAmmo;
        this.isFiring = false;
        this.timeSinceFired = 0;
    }

    /**
     * Constructor tương thích với ảnh đơn
     */
    public Weapon(String name, String imageName, int drawWidth, int offsetX, int offsetY,
            double rotationDeg, double pivotXRatio, double pivotYRatio, double fireDuration,
            int damage, int maxAmmo) {
        this(name, imageName, imageName, drawWidth, offsetX, offsetY, rotationDeg, pivotXRatio, pivotYRatio,
                fireDuration, damage, maxAmmo);
    }

    /**
     * Factory method tạo cấu hình mặc định cho súng AK-47 (25 viên đạn, 40 damage)
     */
    public static Weapon createDefaultAK47() {
        return new Weapon("AK-47", "ak47_normal.png", "ak47_shooting.png", 450, 50, 230, -15.0, 0.8, 0.8, 0.1, 40, 30);
    }

    /**
     * Factory method tạo cấu hình mặc định cho Súng Lục Pistol (12 viên đạn, 30
     * damage)
     */
    public static Weapon createDefaultPistol() {
        return new Weapon("SÚNG LỤC", "pistol_normal.png", "pistol_shooting.png", 350, -40, 20, 5.0, 0.8, 0.8, 0.08,
                30, 15);
    }

    public String getName() {
        return name;
    }

    public int getDamage() {
        return damage;
    }

    public int getMaxAmmo() {
        return maxAmmo;
    }

    public int getCurrentAmmo() {
        return currentAmmo;
    }

    public boolean canShoot() {
        return currentAmmo > 0;
    }

    /**
     * Kích hoạt hiệu ứng nổ súng và tiêu hao 1 viên đạn.
     * 
     * @return true nếu phát bắn thành công, false nếu hết đạn.
     */
    public boolean triggerFire() {
        if (currentAmmo <= 0) {
            return false;
        }
        currentAmmo--;
        this.isFiring = true;
        this.timeSinceFired = 0;
        return true;
    }

    /**
     * Cập nhật thời gian chớp sáng sau khi bắn
     */
    public void update(double deltaTime) {
        if (isFiring) {
            timeSinceFired += deltaTime;
            if (timeSinceFired > fireDuration) {
                isFiring = false;
            }
        }
    }

    /**
     * Vẽ khẩu súng ở góc phải dưới màn hình với góc xoay tương ứng
     */
    public void render(Graphics2D g, int screenWidth, int screenHeight) {
        String activeImgName = isFiring ? shootingImageName : normalImageName;
        Image activeImg = ShooterAssetManager.getImage(activeImgName);
        if (activeImg == null) {
            activeImg = ShooterAssetManager.getImage(normalImageName);
            if (activeImg == null)
                return;
        }

        Image normalImg = ShooterAssetManager.getImage(normalImageName);
        int baseW = (normalImg != null && normalImg.getWidth(null) > 0) ? normalImg.getWidth(null)
                : activeImg.getWidth(null);
        int baseH = (normalImg != null && normalImg.getHeight(null) > 0) ? normalImg.getHeight(null)
                : activeImg.getHeight(null);
        if (baseW <= 0 || baseH <= 0)
            return;

        double scale = (double) drawWidth / baseW;
        int curW = (int) (activeImg.getWidth(null) * scale);
        int curH = (int) (activeImg.getHeight(null) * scale);

        int startX = screenWidth - curW + offsetX;
        int startY = screenHeight - curH + offsetY;

        double pivotX = startX + curW * pivotXRatio;
        double pivotY = startY + curH * pivotYRatio;

        AffineTransform oldTransform = g.getTransform();
        g.rotate(Math.toRadians(rotationDeg), pivotX, pivotY);

        g.drawImage(activeImg, startX, startY, curW, curH, null);

        g.setTransform(oldTransform);
    }

    public boolean isFiring() {
        return isFiring;
    }

    public String getNormalImageName() {
        return normalImageName;
    }

    public String getShootingImageName() {
        return shootingImageName;
    }

    public String getImageName() {
        return normalImageName;
    }

    public int getDrawWidth() {
        return drawWidth;
    }
}
