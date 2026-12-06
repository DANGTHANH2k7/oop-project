package app.games.shooter;

import app.core.SceneManager;
import app.games.common.GamePanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Màn chơi Minigame Bắn Súng Quái Rơi (Target Shooter 2D).
 */
public class ShooterGamePanel extends GamePanel {
    public static final String SCENE_NAME = "SHOOTER_GAME";

    public ShooterGamePanel() {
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
        // Placeholder cập nhật logic shooter, wave quái rơi
    }

    @Override
    protected void renderGame(Graphics2D g) {
        g.setColor(new Color(30, 25, 40));
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 32));
        g.drawString("MINIGAME BẮN SÚNG (TARGET SHOOTER)", 350, 300);

        g.setFont(new Font("SansSerif", Font.PLAIN, 18));
        g.setColor(new Color(200, 200, 200));
        g.drawString("Nhấn ESC để quay lại Dashboard", 510, 360);
    }
}

