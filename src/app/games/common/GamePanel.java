package app.games.common;

import app.core.Scene;
import javax.swing.*;
import java.awt.*;

public abstract class GamePanel extends JPanel implements Scene {
    protected Timer gameTimer;
    protected boolean running = false;
    protected final String sceneName;

    public GamePanel(String sceneName) {
        this.sceneName = sceneName;
        setPreferredSize(new Dimension(1280, 720));
        setFocusable(true);
        // Optimized 60 FPS loop
        gameTimer = new Timer(16, e -> {
            if (running) {
                updateGame();
                repaint();
            }
        });
    }

    @Override public String getSceneName() { return sceneName; }
    @Override public JPanel getPanel() { return this; }
    @Override public void onEnter() { running = true; gameTimer.start(); requestFocusInWindow(); }
    @Override public void onExit() { running = false; gameTimer.stop(); }

    protected abstract void updateGame();
    protected abstract void renderGame(Graphics2D g);

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        renderGame((Graphics2D) g);
    }
}