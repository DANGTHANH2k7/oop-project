package app.core;

import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Cửa sổ chính của ứng dụng Game (kích thước chuẩn 1280x720).
 * Sử dụng CardLayout để chứa và chuyển đổi giữa các Scene.
 */
public class GameWindow {
    public static final int WINDOW_WIDTH = 1280;
    public static final int WINDOW_HEIGHT = 720;

    private final JFrame frame;
    private final CardLayout cardLayout;
    private final JPanel container;

    public GameWindow(String title) {
        frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(false);

        cardLayout = new CardLayout();
        container = new JPanel(cardLayout);
        container.setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));

        frame.setContentPane(container);
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    public void addScene(Scene scene) {
        container.add(scene.getPanel(), scene.getSceneName());
    }

    public void showScene(String sceneName) {
        cardLayout.show(container, sceneName);
    }

    public void display() {
        frame.setVisible(true);
    }

    public JFrame getFrame() {
        return frame;
    }
}
