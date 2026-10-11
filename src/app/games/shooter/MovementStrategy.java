package app.games.shooter;

/**
 * Strategy interface định nghĩa hành vi di chuyển của mục tiêu (Target).
 * Giúp tách rời logic di chuyển ra khỏi cây phả hệ kế thừa của Target, tuân thủ nguyên lý OCP.
 */
public interface MovementStrategy {
    void update(Target target, double deltaTime);

    default boolean isMovingLeft() {
        return false;
    }
}
