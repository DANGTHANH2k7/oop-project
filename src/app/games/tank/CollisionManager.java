package app.games.tank;

import java.awt.Shape;
import java.awt.geom.Area;
import java.util.List;

public class CollisionManager {
    public static boolean isColliding(Shape a, Shape b) {
        Area areaA = new Area(a);
        areaA.intersect(new Area(b));
        return !areaA.isEmpty();
    }

    public static boolean isCollidingWithWalls(Shape entity, List<Shape> walls) {
        for (Shape wall : walls) {
            if (isColliding(entity, wall)) return true;
        }
        return false;
    }
}