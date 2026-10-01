package app.core;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.InputStream;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

/**
 * Quản lý phát nhạc nền (BGM) và hiệu ứng âm thanh (SFX).
 * Hỗ trợ định dạng âm thanh WAV chuẩn Java Sound API.
 */
public class AudioManager {
    private static AudioManager instance;
    private Clip currentBgm;

    public AudioManager() {
        instance = this;
    }

    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    /**
     * Nạp Clip từ đường dẫn tương đối (hỗ trợ cả JAR stream và local file).
     */
    public Clip loadClip(String path) {
        String resourcePath = path.startsWith("/") ? path : "/" + path;

        try {
            InputStream is = getClass().getResourceAsStream(resourcePath);
            if (is != null) {
                try (BufferedInputStream bis = new BufferedInputStream(is);
                        AudioInputStream ais = AudioSystem.getAudioInputStream(bis)) {
                    Clip clip = AudioSystem.getClip();
                    clip.open(ais);
                    return clip;
                }
            }

            File file = new File(path);
            if (file.exists()) {
                try (AudioInputStream ais = AudioSystem.getAudioInputStream(file)) {
                    Clip clip = AudioSystem.getClip();
                    clip.open(ais);
                    return clip;
                }
            }
        } catch (Exception e) {
            System.err.println("[AudioManager] Lỗi nạp âm thanh " + path + ": " + e.getMessage());
        }

        return null;
    }

    public void playBgm(String path, boolean loop) {
        stopBgm();
        currentBgm = loadClip(path);
        if (currentBgm != null) {
            if (loop) {
                currentBgm.loop(Clip.LOOP_CONTINUOUSLY);
            } else {
                currentBgm.start();
            }
        }
    }

    public void stopBgm() {
        if (currentBgm != null && currentBgm.isRunning()) {
            currentBgm.stop();
            currentBgm.close();
        }
        currentBgm = null;
    }

    public void playSfx(String path) {
        Clip clip = loadClip(path);
        if (clip != null) {
            clip.start();
        }
    }
}
