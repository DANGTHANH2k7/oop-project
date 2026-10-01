package app.dashboard;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * Vật thể tương tác trong phòng Dashboard (Máy tính, Bản đồ, Bảng thành tích).
 */
public class InteractiveItem {
    private final String id;
    private final String name;
    private final String description;
    private final Rectangle bounds;
    private boolean hovered = false;
    private final Runnable onClickAction;

    public InteractiveItem(String id, String name, String description, Rectangle bounds, Runnable onClickAction) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.bounds = bounds;
        this.onClickAction = onClickAction;
    }

    public boolean contains(int mx, int my) {
        return bounds.contains(mx, my);
    }

    public void render(Graphics2D g) {
        if (hovered) {
            // Hiệu ứng phát sáng viền khi hover
            g.setColor(new Color(255, 215, 0, 180));
            g.fillRect(bounds.x - 4, bounds.y - 4, bounds.width + 8, bounds.height + 8);
        }

        g.setColor(hovered ? new Color(70, 130, 180) : new Color(50, 70, 100));
        g.fillRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 12, 12);

        g.setColor(Color.WHITE);
        g.drawRoundRect(bounds.x, bounds.y, bounds.width, bounds.height, 12, 12);
        g.drawString(name, bounds.x + 15, bounds.y + bounds.height / 2 + 5);
    }

    public void triggerClick() {
        if (onClickAction != null) {
            onClickAction.run();
        }
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public boolean isHovered() {
        return hovered;
    }

    public void setHovered(boolean hovered) {
        this.hovered = hovered;
    }
}
