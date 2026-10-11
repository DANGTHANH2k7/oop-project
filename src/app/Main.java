package app;

import app.core.GameWindow;
import app.core.SceneManager;
import app.dashboard.DashboardPanel;
import app.games.shooter.ShootingLobbyScene;
import app.games.tank.TankGamePanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Điểm khởi chạy chính (Entry Point) của ứng dụng đồ án OOP.
 */
public class Main {
    public static void main(String[] args) {
        // Đảm bảo giao diện khởi chạy an toàn trên Swing Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            try {
                // Thiết lập Look & Feel theo hệ điều hành
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fallback mặc định nếu có lỗi
            }

            // 1. Tạo cửa sổ chính
            GameWindow window = new GameWindow("OOP Project - Interactive Dashboard & Games (Java 17)");

            // 2. Khởi tạo SceneManager và đăng ký các màn hình
            SceneManager sceneManager = new SceneManager(window);
            sceneManager.registerScene(new DashboardPanel());
            sceneManager.registerScene(new TankGamePanel());
            sceneManager.registerScene(new ShootingLobbyScene());

            // 3. Mặc định mở vào Dashboard
            sceneManager.switchScene(DashboardPanel.SCENE_NAME);

            // 4. Hiển thị cửa sổ
            window.display();
        });
    }
}
