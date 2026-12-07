package app.core;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import javax.imageio.ImageIO;

/**
 * Nạp tài nguyên hình ảnh thông minh, tự động tìm kiếm trong toàn bộ cấu trúc dự án.
 */
public class AssetLoader {

    private AssetLoader() {}

    public static BufferedImage loadImage(String path) {
        // 1. Thử nạp qua ClassLoader (Dùng cho JAR hoặc Resources chuẩn)
        String resourcePath = path.startsWith("/") ? path : "/" + path;
        try (InputStream is = AssetLoader.class.getResourceAsStream(resourcePath)) {
            if (is != null) return ImageIO.read(is);
        } catch (Exception ignored) {}

        // 2. Thử các đường dẫn tương đối từ thư mục làm việc (Working Directory)
        // Chúng ta sẽ thử các "biến thể" phổ biến mà bạn đang dùng
        String[] searchPaths = {
            path,                                  // Giữ nguyên (ví dụ: assets/images/...)
            "src/" + path,                         // Thêm src/
            "src/app/" + path,                     // Thêm src/app/
            path.replace("app/", "")      // Thử bỏ tiền tố app/ nếu có
        };

        for (String s : searchPaths) {
            File file = new File(s);
            if (file.exists()) {
                try {
                    return ImageIO.read(file);
                } catch (Exception ignored) {}
            }
        }

        System.err.println("[AssetLoader] KHÔNG TÌM THẤY ẢNH: " + path);
        return null;
    }
}