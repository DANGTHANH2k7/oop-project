package app.core;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import javax.imageio.ImageIO;

/**
 * Nạp tài nguyên hình ảnh an toàn cho cả khi chạy trong IDE và khi đóng gói
 * Runnable JAR.
 */
public class AssetLoader {

    private AssetLoader() {
        // Utility class
    }

    /**
     * Nạp ảnh từ đường dẫn tương đối (ví dụ: "assets/images/dashboard/bg.png").
     * Ưu tiên tìm trong ClassLoader (JAR), nếu không thấy fallback sang hệ thống
     * file cục bộ.
     */
    public static BufferedImage loadImage(String path) {
        // Chuẩn hóa đường dẫn cho ClassLoader (bắt đầu bằng '/')
        String resourcePath = path.startsWith("/") ? path : "/" + path;

        try (InputStream is = AssetLoader.class.getResourceAsStream(resourcePath)) {
            if (is != null) {
                return ImageIO.read(is);
            }
        } catch (Exception e) {
            System.err.println("[AssetLoader] Lỗi đọc stream: " + path + " -> " + e.getMessage());
        }

        // Fallback: Tìm trực tiếp từ thư mục làm việc cục bộ
        File file = new File(path);
        if (file.exists()) {
            try {
                return ImageIO.read(file);
            } catch (Exception e) {
                System.err.println("[AssetLoader] Lỗi đọc file: " + path + " -> " + e.getMessage());
            }
        }

        System.err.println("[AssetLoader] Không tìm thấy ảnh: " + path);
        return null;
    }
}
