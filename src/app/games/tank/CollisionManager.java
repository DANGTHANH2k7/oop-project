package app.games.tank;

import java.awt.Shape;
import java.awt.geom.Area;
import java.util.List;

public class CollisionManager {
    public static boolean checkIntersection(Shape s1, Shape s2) {
        Area a1 = new Area(s1);
        Area a2 = new Area(s2);
        a1.intersect(a2);
        return !a1.isEmpty();
    }

    public static boolean isCollidingWithWalls(Shape entity, List<Shape> walls) {
        for (Shape wall : walls) {
            if (checkIntersection(entity, wall)) return true;
        }
        return false;
    }
}