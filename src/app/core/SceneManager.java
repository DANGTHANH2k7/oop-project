package app.core;

import java.util.HashMap;
import java.util.Map;

/**
 * Quản lý vòng đời và điều hướng chuyển đổi giữa các Scene.
 */
public class SceneManager {
    private static SceneManager instance;

    private final GameWindow gameWindow;
    private final Map<String, Scene> scenes = new HashMap<>();
    private Scene currentScene;

    public SceneManager(GameWindow gameWindow) {
        this.gameWindow = gameWindow;
        instance = this;
    }

    public static SceneManager getInstance() {
        return instance;
    }

    public void registerScene(Scene scene) {
        scenes.put(scene.getSceneName(), scene);
        gameWindow.addScene(scene);
    }

    public void switchScene(String sceneName) {
        Scene nextScene = scenes.get(sceneName);
        if (nextScene == null) {
            System.err.println("[SceneManager] Không tìm thấy Scene: " + sceneName);
            return;
        }

        if (currentScene != null) {
            currentScene.onExit();
        }

        currentScene = nextScene;
        gameWindow.showScene(sceneName);
        currentScene.onEnter();
        currentScene.getPanel().requestFocusInWindow();
    }

    public Scene getCurrentScene() {
        return currentScene;
    }
}
