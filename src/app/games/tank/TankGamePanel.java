package app.games.tank;

import app.core.SceneManager;
import app.games.common.GamePanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Màn chơi Minigame Xe Tăng (Battle Tank 2D).
 */
public class TankGamePanel extends GamePanel {
    public static final String SCENE_NAME = "TANK_GAME";

    public TankGamePanel() {
        super(SCENE_NAME);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    // Trở về Dashboard
                    SceneManager.getInstance().switchScene("DASHBOARD");
                }
            }
        });
    }

    @Override
    protected void updateGame() {
        // Placeholder cập nhật logic tank & map
    }

    @Override
    protected void renderGame(Graphics2D g) {
        g.setColor(new Color(25, 30, 40));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 32));
        g.drawString("MINIGAME XE TĂNG (BATTLE TANK)", 380, 300);

        g.setFont(new Font("SansSerif", Font.PLAIN, 18));
        g.setColor(new Color(200, 200, 200));
        g.drawString("Nhấn ESC để quay lại Dashboard", 510, 360);
    }
}
