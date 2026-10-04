package app.games.tank;
import app.games.common.GameObject;

public abstract class PowerUp extends GameObject {
    protected String type;
    protected long spawnTime;

    public PowerUp(double x, double y, String type) {
        super(x, y, 30, 30);
        this.type = type;
        this.spawnTime = System.currentTimeMillis();
    }

    @Override
    public void update() {
        if (System.currentTimeMillis() - spawnTime > 15000) active = false;
    }

    public abstract void apply(Tank t);
}