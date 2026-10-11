package app.games.shooter;

import app.core.SceneManager;
import app.games.common.GamePanel;
import app.core.GameWindow;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ShootingLobbyScene extends GamePanel {
    public static final String SCENE_NAME = "SHOOTER_GAME";

    // Vị trí các nút bấm nằm ở bên trái khung trắng mờ
    private final Rectangle btnEasy = new Rectangle(240, 220, 240, 50);
    private final Rectangle btnMedium = new Rectangle(240, 290, 240, 50);
    private final Rectangle btnHard = new Rectangle(240, 360, 240, 50);
    private final Rectangle btnExit = new Rectangle(240, 470, 240, 50);

    public ShootingLobbyScene() {
        super(SCENE_NAME);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                Point p = e.getPoint();
                if (btnEasy.contains(p))
                    startGame(Difficulty.EASY);
                else if (btnMedium.contains(p))
                    startGame(Difficulty.MEDIUM);
                else if (btnHard.contains(p))
                    startGame(Difficulty.HARD);
                else if (btnExit.contains(p))
                    SceneManager.getInstance().switchScene("DASHBOARD");
            }
        });
    }

    private void startGame(Difficulty difficulty) {
        MiniGameListener listener = reward -> {
            System.out.println("MiniGame hoàn thành! Nhận thưởng: " + reward);
            SceneManager.getInstance().switchScene(SCENE_NAME);
        };

        ShootingMiniGame game = new ShootingMiniGame(listener, difficulty);
        SceneManager.getInstance().registerScene(game);
        SceneManager.getInstance().switchScene(ShootingMiniGame.SCENE_NAME);
    }

    @Override
    protected void updateGame() {
        // Lobby không có logic cập nhật theo thời gian
    }

    @Override
    protected void renderGame(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // 1. Vẽ hình nền Pixel Art
        Image bgImg = ShooterAssetManager.getRawImage("lobby_bg.png");
        if (bgImg != null) {
            g.drawImage(bgImg, 0, 0, getWidth(), getHeight(), null);
        } else {
            g.setColor(new Color(30, 25, 40));
            g.fillRect(0, 0, getWidth(), getHeight());
        }

        // 2. Tọa độ & kích thước khung trắng mờ trung tâm
        int frameX = 190;
        int frameY = 90;
        int frameW = 900;
        int frameH = 540;

        // Bóng đổ mờ phía sau khung
        g.setColor(new Color(0, 0, 0, 90));
        g.fillRoundRect(frameX + 6, frameY + 6, frameW, frameH, 30, 30);

        // Khung trắng mờ (Translucent White Box)
        g.setColor(new Color(255, 255, 255, 215));
        g.fillRoundRect(frameX, frameY, frameW, frameH, 30, 30);

        // Viền khung
        g.setColor(new Color(44, 62, 80, 160));
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(frameX, frameY, frameW, frameH, 30, 30);

        // Vạch phân cách dọc giữa bên trái (Nút) và bên phải (Hướng dẫn)
        int divideX = 530;
        g.setColor(new Color(180, 190, 200, 180));
        g.setStroke(new BasicStroke(2));
        g.drawLine(divideX, frameY + 40, divideX, frameY + frameH - 40);

        // --- BÊN TRÁI: CHỌN ĐỘ KHÓ ---
        g.setColor(new Color(44, 62, 80));
        g.setFont(new Font("SansSerif", Font.BOLD, 26));
        g.drawString("CHỌN ĐỘ KHÓ", 260, 165);

        drawButton(g, btnEasy, "DỄ", new Color(46, 204, 113));
        drawButton(g, btnMedium, "VỪA", new Color(241, 196, 15));
        drawButton(g, btnHard, "KHÓ", new Color(231, 76, 60));
        drawButton(g, btnExit, "THOÁT GAME", new Color(127, 140, 141));

        // --- BÊN PHẢI: HƯỚNG DẪN CHƠI ---
        int infoX = 570;
        int infoY = 165;

        g.setColor(new Color(44, 62, 80));
        g.setFont(new Font("SansSerif", Font.BOLD, 26));
        g.drawString("HƯỚNG DẪN CHƠI", infoX, infoY);

        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.setColor(new Color(44, 62, 80));

        int lineY = infoY + 45;
        g.drawString("🎯 MỤC TIÊU:", infoX, lineY);
        g.setFont(new Font("SansSerif", Font.PLAIN, 15));
        g.setColor(new Color(60, 70, 80));
        lineY += 25;
        g.drawString("   Tiêu diệt nhiều mục tiêu nhất có thể trước", infoX, lineY);
        lineY += 22;
        g.drawString("   khi hết thời gian đếm ngược.", infoX, lineY);

        lineY += 35;
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.setColor(new Color(44, 62, 80));
        g.drawString("🖱️ ĐIỀU KHIỂN:", infoX, lineY);
        g.setFont(new Font("SansSerif", Font.PLAIN, 15));
        g.setColor(new Color(60, 70, 80));
        lineY += 25;
        g.drawString("   • Di chuyển chuột để ngắm nòng súng.", infoX, lineY);
        lineY += 22;
        g.drawString("   • Nhấn chuột trái để nổ súng bắn.", infoX, lineY);

        lineY += 35;
        g.setFont(new Font("SansSerif", Font.BOLD, 16));
        g.setColor(new Color(44, 62, 80));
        g.drawString("⭐ ĐIỂM SỐ & QUY TẮC:", infoX, lineY);
        g.setFont(new Font("SansSerif", Font.PLAIN, 15));
        g.setColor(new Color(60, 70, 80));
        lineY += 25;
        Weapon defAk = Weapon.createDefaultAK47();
        Weapon defPistol = Weapon.createDefaultPistol();
        g.drawString(String.format("   • Phím Q: Đổi súng (%s: %d viên | %s: %d viên)",
                defAk.getName(), defAk.getMaxAmmo(), defPistol.getName(), defPistol.getMaxAmmo()), infoX, lineY);
        lineY += 22;
        g.drawString(String.format("   • Sát thương: %s %d HP | %s %d HP",
                defAk.getName(), defAk.getDamage(), defPistol.getName(), defPistol.getDamage()), infoX, lineY);
        lineY += 22;
        g.drawString("   • Thanh máu: Xanh lá tụt dần, hóa Đỏ là chết!", infoX, lineY);
        lineY += 22;
        g.drawString("   • Bia đứng yên: +10đ | Bia di chuyển: +15đ", infoX, lineY);
        lineY += 22;
        g.drawString("   • Bắn trượt: -5 điểm (tối thiểu 0 điểm)", infoX, lineY);
    }

    private void drawButton(Graphics2D g, Rectangle rect, String text, Color color) {
        // Bo góc nút bấm
        g.setColor(color);
        g.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 16, 16);

        // Viền nút
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 16, 16);

        // Chữ trong nút
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 20));
        FontMetrics fm = g.getFontMetrics();
        int textX = rect.x + (rect.width - fm.stringWidth(text)) / 2;
        int textY = rect.y + ((rect.height - fm.getHeight()) / 2) + fm.getAscent();
        g.drawString(text, textX, textY);
    }

    public static void main(String[] args) {
        // Test độc lập giao diện Lobby
        GameWindow gameWindow = new GameWindow("Shooter Game Lobby Test");
        SceneManager sceneManager = new SceneManager(gameWindow);

        ShootingLobbyScene lobby = new ShootingLobbyScene();
        sceneManager.registerScene(lobby);

        gameWindow.display();
        sceneManager.switchScene(ShootingLobbyScene.SCENE_NAME);
    }
}
