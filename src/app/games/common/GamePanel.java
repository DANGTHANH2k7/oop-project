package app.games.common;

import app.core.Scene;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Lớp trừu tượng đại diện cho Panel trò chơi với vòng lặp Game Loop 60 FPS cố
 * định.
 * Kế thừa JPanel và hiện thực interface Scene.
 */
public abstract class GamePanel extends JPanel implements Scene {
    public static final int TARGET_FPS = 60;
    public static final int FRAME_DELAY_MS = 1000 / TARGET_FPS;

    protected Timer gameTimer;
    protected boolean running = false;
    protected final String sceneName;

    public GamePanel(String sceneName) {
        this.sceneName = sceneName;
        setPreferredSize(new Dimension(1280, 720));
        setBackground(Color.BLACK);
        setFocusable(true);

        // Khởi tạo Game Loop Timer chạy trên Event Dispatch Thread của Swing
        gameTimer = new Timer(FRAME_DELAY_MS, e -> {
            if (running) {
                updateGame();
                repaint();
            }
        });
    }

    @Override
    public String getSceneName() {
        return sceneName;
    }

    @Override
    public JPanel getPanel() {
        return this;
    }

    @Override
    public void onEnter() {
        startGame();
    }

    @Override
    public void onExit() {
        pauseGame();
    }

    public void startGame() {
        running = true;
        if (!gameTimer.isRunning()) {
            gameTimer.start();
        }
    }

    public void pauseGame() {
        running = false;
        if (gameTimer.isRunning()) {
            gameTimer.stop();
        }
    }

    /**
     * Cập nhật toàn bộ logic vị trí, va chạm, AI.
     */
    protected abstract void updateGame();

    /**
     * Vẽ toàn bộ thực thể và UI trong game.
     */
    protected abstract void renderGame(Graphics2D g);

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        renderGame(g2d);
    }
}
