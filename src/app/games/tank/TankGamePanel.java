package app.games.tank;

import app.core.Scene;
import app.core.SceneManager;
import app.dashboard.DashboardPanel;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class TankGamePanel extends JPanel implements Scene {
    public static final String SCENE_NAME = "TANK_GAME";
    enum GameState { MISSION_BRIEFING, SELECT_LEVEL, DEPLOYED, MISSION_REPORT }
    private GameState state = GameState.MISSION_BRIEFING;
    
    private Tank p1, p2;
    private List<Shape> walls = new ArrayList<>();
    private List<Particle> particles = new ArrayList<>();
    private Set<Integer> activeKeys = new HashSet<>();
    private Rectangle deployBtn, recruitBtn, veteranBtn, eliteBtn;

    public TankGamePanel() {
        setPreferredSize(new Dimension(1280, 720));
        setBackground(new Color(245, 245, 245)); // Màu sáng trắng sạch sẽ
        setFocusable(true);
        
        deployBtn = new Rectangle(540, 530, 200, 60);
        recruitBtn = new Rectangle(200, 380, 250, 100);
        veteranBtn = new Rectangle(515, 380, 250, 100);
        eliteBtn = new Rectangle(830, 380, 250, 100);

        new javax.swing.Timer(16, e -> {
            handleInput(activeKeys);
            if (state == GameState.DEPLOYED) update();
            particles.forEach(Particle::update);
            particles.removeIf(p -> p.life <= 0);
            repaint();
        }).start();

        setupEvents();
    }

    private void setupEvents() {
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { activeKeys.add(e.getKeyCode()); }
            @Override public void keyReleased(KeyEvent e) { activeKeys.remove(e.getKeyCode()); }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                Point p = e.getPoint();
                if (state == GameState.MISSION_BRIEFING && deployBtn.contains(p)) state = GameState.SELECT_LEVEL;
                else if (state == GameState.SELECT_LEVEL) {
                    if (recruitBtn.contains(p)) startMission(GameConfig.Difficulty.EASY);
                    if (veteranBtn.contains(p)) startMission(GameConfig.Difficulty.MEDIUM);
                    if (eliteBtn.contains(p)) startMission(GameConfig.Difficulty.HARD);
                } else if (state == GameState.MISSION_REPORT) state = GameState.SELECT_LEVEL;
            }
        });
    }

    private void initSuperMaze(GameConfig.Difficulty diff) {
        walls.clear();
        // Lưới dày đặc hơn (14x8) để tạo sự rắc rối
        int rows = 8, cols = 14;
        int cellW = 85, cellH = 75;
        int offX = 50, offY = 60;
        int thick = 8; // Tường mỏng để tạo nhiều không gian bắn

        boolean[][] vWalls = new boolean[rows][cols + 1];
        boolean[][] hWalls = new boolean[rows + 1][cols];
        for(int r=0; r<=rows; r++) for(int c=0; c<cols; c++) hWalls[r][c] = true;
        for(int r=0; r<rows; r++) for(int c=0; c<=cols; c++) vWalls[r][c] = true;

        // Thuật toán DFS (Recursive Backtracking) - Đảm bảo liên thông 100%
        boolean[][] visited = new boolean[rows][cols];
        Stack<int[]> stack = new Stack<>();
        stack.push(new int[]{0, 0});
        visited[0][0] = true;
        Random rand = new Random();

        while (!stack.isEmpty()) {
            int[] curr = stack.peek();
            List<int[]> neighbors = new ArrayList<>();
            int[][] dirs = {{0,1}, {0,-1}, {1,0}, {-1,0}};
            for (int[] d : dirs) {
                int nr = curr[0] + d[0], nc = curr[1] + d[1];
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && !visited[nr][nc])
                    neighbors.add(new int[]{nr, nc, d[0], d[1]});
            }
            if (!neighbors.isEmpty()) {
                int[] next = neighbors.get(rand.nextInt(neighbors.size()));
                visited[next[0]][next[1]] = true;
                if (next[2] == 1) hWalls[next[0]][next[1]] = false; // Xóa tường ngang
                else if (next[2] == -1) hWalls[curr[0]][curr[1]] = false;
                else if (next[3] == 1) vWalls[next[0]][next[1]] = false; // Xóa tường dọc
                else if (next[3] == -1) vWalls[curr[0]][curr[1]] = false;
                stack.push(new int[]{next[0], next[1]});
            } else stack.pop();
        }

        // BƯỚC QUAN TRỌNG: Phá thêm tường dựa trên độ khó để tạo vòng lặp (Cycles)
        // Càng khó càng ít phá tường để mê cung rắc rối như mạng nhện
        double breakExtra = (diff == GameConfig.Difficulty.EASY) ? 0.5 : (diff == GameConfig.Difficulty.MEDIUM ? 0.3 : 0.15);
        for(int r=1; r<rows; r++) {
            for(int c=1; c<cols; c++) {
                if (rand.nextDouble() < breakExtra) hWalls[r][c] = false;
                if (rand.nextDouble() < breakExtra) vWalls[r][c] = false;
            }
        }

        // Đảm bảo khu vực xuất phát của P1 và P2 luôn rộng rãi
        hWalls[1][0] = false; vWalls[0][1] = false;
        hWalls[rows-1][cols-1] = false; vWalls[rows-1][cols-1] = false;

        // Vẽ tường vào List
        for(int r=0; r<=rows; r++) for(int c=0; c<cols; c++)
            if (hWalls[r][c]) walls.add(new Rectangle(offX + c*cellW, offY + r*cellH, cellW + thick, thick));
        for(int r=0; r<rows; r++) for(int c=0; c<=cols; c++)
            if (vWalls[r][c]) walls.add(new Rectangle(offX + c*cellW, offY + r*cellH, thick, cellH + thick));

        // Thêm chướng ngại vật kim cương ở tâm các ô trống
        for(int i=0; i<15; i++) {
            int rx = rand.nextInt(cols), ry = rand.nextInt(rows);
            addDiamond(offX + rx*cellW + cellW/2, offY + ry*cellH + cellH/2);
        }
    }

    private void addDiamond(int x, int y) {
        Polygon p = new Polygon();
        p.addPoint(x, y - 12); p.addPoint(x + 12, y); p.addPoint(x, y + 12); p.addPoint(x - 12, y);
        walls.add(p);
    }

    private void startMission(GameConfig.Difficulty diff) {
        initSuperMaze(diff);
        p1 = new Tank(95, 105, 0, new Color(192, 57, 43)); 
        p2 = new Tank(1185, 615, Math.PI, new Color(39, 174, 96));
        state = GameState.DEPLOYED;
    }

    private void update() {
        p1.updateBullets(walls); p2.updateBullets(walls);
        checkHit(p1); checkHit(p2);
    }

    private void checkHit(Tank t) {
        List<Bullet> all = new ArrayList<>(p1.getActiveBullets());
        all.addAll(p2.getActiveBullets());
        for (Bullet b : all) {
            if (t.isAlive() && t.getBounds().intersects(b.getBounds2D())) {
                t.die();
                for(int i=0; i<80; i++) particles.add(new Particle(t.x, t.y, Color.ORANGE));
                state = GameState.MISSION_REPORT;
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (state == GameState.MISSION_BRIEFING) drawBriefing(g2d);
        else if (state == GameState.SELECT_LEVEL) drawSelection(g2d);
        else {
            g2d.setColor(new Color(40, 40, 40)); // Tường màu xám đen nổi bật trên nền trắng
            for (Shape s : walls) g2d.fill(s);
            p1.draw(g2d); p2.draw(g2d);
            particles.forEach(p -> p.draw(g2d));
            if (state == GameState.MISSION_REPORT) drawReport(g2d);
        }
    }

    private void drawBriefing(Graphics2D g) {
        g.setColor(new Color(25, 30, 35)); g.fillRect(0, 0, 1280, 720);
        g.setColor(new Color(230, 126, 34)); g.setFont(new Font("Stencil", Font.BOLD, 65));
        g.drawString("IRON FURY: TACTICAL MAZE", 220, 150);

        // Khung chỉ thị tác chiến
        g.setColor(new Color(50, 55, 65));
        g.fillRoundRect(340, 220, 600, 260, 20, 20);
        g.setColor(new Color(230, 126, 34));
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(340, 220, 600, 260, 20, 20);

        g.setFont(new Font("Segoe UI", Font.BOLD, 28));
        g.drawString("--- CHỈ THỊ TÁC CHIẾN ---", 470, 265);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        g.setColor(Color.WHITE);
        g.drawString("• QUÂN ĐỎ (P1): WASD | Bắn: SPACE", 380, 315);
        g.drawString("• QUÂN XANH (P2): MŨI TÊN | Bắn: ENTER", 380, 360);
        g.drawString("• ĐỊA HÌNH: Mê cung liên thông, không ô kín.", 380, 405);
        g.drawString("• CẢNH BÁO: Đạn phản xạ có thể trúng chính mình.", 380, 450);
        
        g.setColor(new Color(192, 57, 43));
        g.fillRoundRect(deployBtn.x, deployBtn.y, deployBtn.width, deployBtn.height, 12, 12);
        g.setColor(Color.WHITE); g.setFont(new Font("Segoe UI", Font.BOLD, 25));
        g.drawString("XUẤT QUÂN", deployBtn.x + 35, deployBtn.y + 38);
    }

    private void drawSelection(Graphics2D g) {
        g.setColor(new Color(20, 20, 20)); g.fillRect(0, 0, 1280, 720);
        g.setColor(Color.WHITE); g.setFont(new Font("Stencil", Font.BOLD, 50));
        g.drawString("CHỌN CẤP ĐỘ CHIẾN TRƯỜNG", 320, 220);
        drawBtn(g, recruitBtn, "TÂN BINH (DỄ)", new Color(39, 174, 96));
        drawBtn(g, veteranBtn, "CHIẾN BINH (VỪA)", new Color(241, 196, 15));
        drawBtn(g, eliteBtn, "HUYỀN THOẠI (KHÓ)", new Color(192, 57, 43));
    }

    private void drawBtn(Graphics2D g, Rectangle r, String txt, Color c) {
        g.setColor(c); g.fillRoundRect(r.x, r.y, r.width, r.height, 15, 15);
        g.setColor(Color.WHITE); g.setFont(new Font("Segoe UI", Font.BOLD, 18));
        g.drawString(txt, r.x + (r.width - g.getFontMetrics().stringWidth(txt))/2, r.y + 58);
    }

    private void drawReport(Graphics2D g) {
        g.setColor(new Color(0,0,0,180)); g.fillRect(0,0,1280,720);
        g.setColor(Color.WHITE); g.setFont(new Font("Stencil", Font.BOLD, 75));
        g.drawString("MISSION COMPLETED!", 300, 350);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        g.drawString("Click chuột để nhận lệnh mới", 500, 420);
    }

    private void handleInput(Set<Integer> keys) {
        if (keys.contains(KeyEvent.VK_ESCAPE)) SceneManager.getInstance().switchScene(DashboardPanel.SCENE_NAME);
        if (state == GameState.DEPLOYED) {
            if (keys.contains(KeyEvent.VK_W)) p1.move(true, walls);
            if (keys.contains(KeyEvent.VK_S)) p1.move(false, walls);
            if (keys.contains(KeyEvent.VK_A)) p1.rotate(true);
            if (keys.contains(KeyEvent.VK_D)) p1.rotate(false);
            if (keys.contains(KeyEvent.VK_SPACE)) p1.shoot();
            if (keys.contains(KeyEvent.VK_UP)) p2.move(true, walls);
            if (keys.contains(KeyEvent.VK_DOWN)) p2.move(false, walls);
            if (keys.contains(KeyEvent.VK_LEFT)) p2.rotate(true);
            if (keys.contains(KeyEvent.VK_RIGHT)) p2.rotate(false);
            if (keys.contains(KeyEvent.VK_ENTER)) p2.shoot();
        }
    }

    @Override public String getSceneName() { return SCENE_NAME; }
    @Override public JPanel getPanel() { return this; }
    @Override public void onEnter() { this.requestFocusInWindow(); state = GameState.MISSION_BRIEFING; particles.clear(); }
    @Override public void onExit() { activeKeys.clear(); }
}