package app.games.shooter;

import java.util.Random;

/**
 * Factory chuyên trách tạo các đối tượng Target (Mục tiêu bắn).
 * Đóng gói logic phân loại, chọn độ cao ngẫu nhiên và tỉ lệ kích thước xa/gần.
 */
public class TargetFactory {
    private static final int[] POSSIBLE_Y = { 1430, 1500, 1600 };
    private final Random rand;

    public TargetFactory() {
        this(new Random());
    }

    public TargetFactory(Random rand) {
        this.rand = rand;
    }

    /**
     * Tạo một đối tượng Target ngẫu nhiên dựa theo độ khó và giới hạn khung nhìn
     */
    public Target createTarget(Difficulty difficulty, int minX, int maxX, int minY, int maxY) {
        double x = minX + rand.nextInt(Math.max(1, maxX - minX - 50));
        double y = POSSIBLE_Y[rand.nextInt(POSSIBLE_Y.length)];

        int width;
        int height;
        if (y == 1430) {
            // Xa nhất: kích thước nhỏ
            width = 60;
            height = 120;
        } else if (y == 1500) {
            // Vừa: kích thước trung bình
            width = 85;
            height = 170;
        } else { // 1600
            // Gần nhất: kích thước to
            width = 110;
            height = 220;
        }

        boolean isMoving = rand.nextDouble() < (difficulty.getSpeedMultiplier() * 0.4);
        if (isMoving) {
            return new RandomMovingTarget(x, y, width, height, difficulty.getSpeedMultiplier(), minX, maxX, minY, maxY);
        } else {
            return new StaticTarget(x, y, width, height);
        }
    }
}
