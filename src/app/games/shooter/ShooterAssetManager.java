package app.games.shooter;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.RGBImageFilter;
import java.awt.image.FilteredImageSource;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ShooterAssetManager {
    private static final Map<String, Image> cache = new HashMap<>();

    public static Image getImage(String name) {
        if (cache.containsKey(name)) return cache.get(name);
        
        try {
            BufferedImage original = loadBufferedImage(name);
            
            // Xóa nền trắng
            Image transparentImg = makeColorTransparent(original, Color.WHITE);
            cache.put(name, transparentImg);
            return transparentImg;
        } catch (IOException e) {
            System.err.println("Cannot load image: " + name);
            return null; // Return null if not found
        }
    }

    public static Image getRawImage(String name) {
        if (cache.containsKey(name + "_raw")) return cache.get(name + "_raw");
        try {
            BufferedImage original = loadBufferedImage(name);
            cache.put(name + "_raw", original);
            return original;
        } catch (IOException e) {
            System.err.println("Cannot load image: " + name);
            return null;
        }
    }

    private static BufferedImage loadBufferedImage(String name) throws IOException {
        String[] paths = {
            "src/app/games/shooter/assets/shooting/" + name,
            "src/assets/shooting/" + name
        };
        for (String p : paths) {
            File f = new File(p);
            if (f.exists()) {
                return ImageIO.read(f);
            }
        }
        java.io.InputStream is = ShooterAssetManager.class.getResourceAsStream("assets/shooting/" + name);
        if (is != null) {
            return ImageIO.read(is);
        }
        throw new IOException("File not found: " + name);
    }

    private static Image makeColorTransparent(BufferedImage im, final Color color) {
        RGBImageFilter filter = new RGBImageFilter() {
            public int markerRGB = color.getRGB() | 0xFF000000;
            // Cho phép sai số khi xóa nền trắng do ảnh có thể bị nén
            public final int evaluate(int srcRGB) {
                int r = (srcRGB & 0x00FF0000) >> 16;
                int g = (srcRGB & 0x0000FF00) >> 8;
                int b = srcRGB & 0x000000FF;
                // Nếu là màu gần trắng (r, g, b > 240) thì cho trong suốt
                if (r > 240 && g > 240 && b > 240) {
                    return 0x00FFFFFF & srcRGB; 
                }
                return srcRGB;
            }
            @Override
            public int filterRGB(int x, int y, int rgb) {
                return evaluate(rgb);
            }
        };

        FilteredImageSource fis = new FilteredImageSource(im.getSource(), filter);
        return Toolkit.getDefaultToolkit().createImage(fis);
    }
}
