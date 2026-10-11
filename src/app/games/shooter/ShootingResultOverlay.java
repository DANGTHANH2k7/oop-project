package app.games.shooter;

import java.awt.*;
import java.util.List;

/**
 * Chịu trách nhiệm hiển thị giao diện bảng kết quả tổng kết (Game Over / Victory).
 * Giúp giải tỏa gánh nặng hiển thị cho ShootingMiniGame, tuân thủ nguyên lý Đơn trách nhiệm (SRP).
 */
public class ShootingResultOverlay {
    private final Rectangle btnReturn = new Rectangle();

    public void render(Graphics2D g, int screenWidth, int screenHeight, int score,
            Difficulty difficulty, double timeRemaining, List<Target> targets,
            WeaponInventory inventory) {

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // 1. Nền tối mờ phủ toàn màn hình
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, screenWidth, screenHeight);

        int cardW = 580;
        int cardH = 430;
        int cardX = (screenWidth - cardW) / 2;
        int cardY = (screenHeight - cardH) / 2;

        // 2. Bóng đổ của bảng kết quả
        g.setColor(new Color(0, 0, 0, 100));
        g.fillRoundRect(cardX + 8, cardY + 8, cardW, cardH, 30, 30);

        // 3. Khung bảng kết quả (Nền kính tối sang trọng)
        g.setColor(new Color(28, 36, 48, 245));
        g.fillRoundRect(cardX, cardY, cardW, cardH, 30, 30);

        // 4. Viền vàng kim loại
        g.setColor(new Color(241, 196, 15, 220));
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(cardX, cardY, cardW, cardH, 30, 30);

        // Đếm số mục tiêu đã tiêu diệt
        boolean allHit = true;
        int hitCount = 0;
        for (Target t : targets) {
            if (t.isHit()) {
                hitCount++;
            } else {
                allHit = false;
            }
        }

        // 5. Tiêu đề trạng thái kết thúc
        g.setFont(new Font("SansSerif", Font.BOLD, 28));
        FontMetrics fm = g.getFontMetrics();
        String title;
        if (allHit) {
            title = "🎉 CHIẾN THẮNG XUẤT SẮC! 🎉";
            g.setColor(new Color(241, 196, 15));
        } else if (inventory.isAllOutOfAmmo()) {
            title = "🚫 HẾT ĐẠN TOÀN BỘ SÚNG!";
            g.setColor(new Color(231, 76, 60));
        } else {
            title = "⏱️ HẾT GIỜ CHIẾN ĐẤU!";
            g.setColor(Color.WHITE);
        }
        int titleX = cardX + (cardW - fm.stringWidth(title)) / 2;
        g.drawString(title, titleX, cardY + 55);

        // 6. Huy hiệu nhận được
        g.setFont(new Font("SansSerif", Font.ITALIC, 17));
        g.setColor(new Color(189, 195, 199));
        String rewardText = "Phần thưởng: Huy hiệu xạ thủ - [" + difficulty.name() + "]";
        int rewardX = cardX + (cardW - g.getFontMetrics().stringWidth(rewardText)) / 2;
        g.drawString(rewardText, rewardX, cardY + 95);

        // 7. Khung hiển thị điểm số nổi bật
        int scoreBoxW = 420;
        int scoreBoxH = 90;
        int scoreBoxX = cardX + (cardW - scoreBoxW) / 2;
        int scoreBoxY = cardY + 120;
        g.setColor(new Color(18, 24, 34, 220));
        g.fillRoundRect(scoreBoxX, scoreBoxY, scoreBoxW, scoreBoxH, 20, 20);
        g.setColor(new Color(46, 204, 113, 150));
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(scoreBoxX, scoreBoxY, scoreBoxW, scoreBoxH, 20, 20);

        g.setFont(new Font("SansSerif", Font.BOLD, 15));
        g.setColor(new Color(149, 165, 166));
        String scoreLabel = "TỔNG ĐIỂM ĐẠT ĐƯỢC";
        int scoreLabelX = cardX + (cardW - g.getFontMetrics().stringWidth(scoreLabel)) / 2;
        g.drawString(scoreLabel, scoreLabelX, scoreBoxY + 30);

        g.setFont(new Font("SansSerif", Font.BOLD, 42));
        g.setColor(new Color(46, 204, 113));
        String scoreVal = score + " ĐIỂM";
        int scoreValX = cardX + (cardW - g.getFontMetrics().stringWidth(scoreVal)) / 2;
        g.drawString(scoreVal, scoreValX, scoreBoxY + 74);

        // 8. Chi tiết thống kê
        g.setFont(new Font("SansSerif", Font.PLAIN, 15));
        g.setColor(new Color(236, 240, 241));
        int statY = cardY + 235;
        g.drawString("🎯 Mục tiêu đã tiêu diệt: " + hitCount + " / " + targets.size(), cardX + 80, statY);
        g.drawString("⏱️ Thời gian còn lại: " + String.format("%.1f", Math.max(0, timeRemaining)) + " giây", cardX + 80,
                statY + 26);

        // Thống kê đạn đã bắn động theo danh sách súng trong Inventory (Single Source of Truth)
        StringBuilder ammoStats = new StringBuilder("🔫 Đạn đã bắn: ");
        List<Weapon> weaponList = inventory.getWeapons();
        for (int i = 0; i < weaponList.size(); i++) {
            Weapon w = weaponList.get(i);
            int fired = w.getMaxAmmo() - w.getCurrentAmmo();
            ammoStats.append(w.getName()).append(" (").append(fired).append("/").append(w.getMaxAmmo()).append(")");
            if (i < weaponList.size() - 1) {
                ammoStats.append(" • ");
            }
        }
        g.drawString(ammoStats.toString(), cardX + 80, statY + 52);

        // 9. Nút bấm "QUAY VỀ MENU"
        btnReturn.setBounds(cardX + (cardW - 240) / 2, cardY + cardH - 80, 240, 52);
        g.setColor(new Color(41, 128, 185));
        g.fillRoundRect(btnReturn.x, btnReturn.y, btnReturn.width, btnReturn.height, 16, 16);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(btnReturn.x, btnReturn.y, btnReturn.width, btnReturn.height, 16, 16);

        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        String btnText = "QUAY VỀ MENU (Enter)";
        int btnTextX = btnReturn.x + (btnReturn.width - g.getFontMetrics().stringWidth(btnText)) / 2;
        int btnTextY = btnReturn.y + ((btnReturn.height - g.getFontMetrics().getHeight()) / 2)
                + g.getFontMetrics().getAscent();
        g.drawString(btnText, btnTextX, btnTextY);
    }

    public boolean isReturnButtonClicked(Point p) {
        return btnReturn.contains(p);
    }

    public Rectangle getReturnButtonBounds() {
        return new Rectangle(btnReturn);
    }
}
