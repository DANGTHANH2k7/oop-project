package app.core;

import javax.swing.JPanel;

/**
 * Interface đại diện cho một màn hình (Scene) trong ứng dụng.
 * Cho phép SceneManager chuyển đổi đa hình giữa Dashboard và các GamePanel.
 */
public interface Scene {
    /**
     * Tên định danh duy nhất cho Scene.
     */
    String getSceneName();

    /**
     * Trả về JPanel giao diện của Scene để gắn vào CardLayout.
     */
    JPanel getPanel();

    /**
     * Kích hoạt khi chuyển vào Scene này (bắt đầu loop, phát nhạc, nạp tài nguyên).
     */
    void onEnter();

    /**
     * Kích hoạt khi rời khỏi Scene này (tạm dừng loop, dừng âm thanh).
     */
    void onExit();
}
