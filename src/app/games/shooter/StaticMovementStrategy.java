package app.games.shooter;

/**
 * Hành vi đứng yên (dành cho bia tĩnh).
 */
public class StaticMovementStrategy implements MovementStrategy {
    @Override
    public void update(Target target, double deltaTime) {
        // Mục tiêu đứng yên không cập nhật tọa độ
    }
}
