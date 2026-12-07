package app.games.tank;
import java.util.Random;

public class PowerUpFactory {
    public static PowerUp create(int x, int y) {
        Random r = new Random();
        int type = r.nextInt(2);
        if (type == 0) return new SpeedPowerUp(x, y);
        else return new ShieldPowerUp(x, y);
    }
}