package app.games.tank;
import java.awt.Shape;

public interface Collidable {
    Shape getBounds();
    void onCollision(Collidable other);
}