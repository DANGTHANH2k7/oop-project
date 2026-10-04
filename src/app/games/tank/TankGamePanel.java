package app.games.tank;

import app.core.AssetLoader;
import app.core.SceneManager;
import app.dashboard.DashboardPanel;
import app.games.common.GamePanel;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

public class TankGamePanel extends GamePanel {
    public static final String SCENE_NAME = "TANK_GAME";
    private enum State { BRIEFING, SELECTION, PLAYING, RESULT }
    private State state = State.BRIEFING;

    private BufferedImage bg;
    private Tank p1, p2;
    private List<Shape> walls = new ArrayList<>();
    private List<PowerUp> powerUps = new ArrayList<>();
    private List<Particle> particles = new ArrayList<>();
    private Set<Integer> keys = new HashSet<>();
    private String winnerText = "";
    
    // Nút bấm xếp dọc (Vertical Stack)
    private Rectangle btnReady = new Rectangle(515, 580, 250, 60);
    private Rectangle btnEasy = new Rectangle(515, 300, 250, 70);
    private Rectangle btnMed = new Rectangle(515, 390, 250, 70);
    private Rectangle btnHard = new Rectangle(515, 480, 250, 70);

    public TankGamePanel() {
        super(SCENE_NAME);
        bg = AssetLoader.loadImage("/assets/images/tank/bg_battle.png");
        setupInput();
    }

    private void setupInput() {
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) { keys.add(e.getKeyCode()); }
            @Override public void keyReleased(KeyEvent e) { keys.remove(e.getKeyCode()); }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                Point p = e.getPoint();
                if (state == State.BRIEFING && btnReady.contains(p)) state = State.SELECTION;
                else if (state == State.SELECTION) {
                    if (btnEasy.contains(p)) initMission(0.6);
                    else if (btnMed.contains(p)) initMission(0.35);
                    else if (btnHard.contains(p)) initMission(0.15);
                } else if (state == State.RESULT) state = State.BRIEFING;
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                Point p = e.getPoint();
                boolean h = (state == State.BRIEFING && btnReady.contains(p)) ||
                            (state == State.SELECTION && (btnEasy.contains(p) || btnMed.contains(p) || btnHard.contains(p)));
                setCursor(h ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });
    }

    private void initMission(double bp) {
        walls.clear(); powerUps.clear(); particles.clear();
        generateWhiteMaze(bp);
        p1 = new Tank(100, 110, 0, new Color(210, 45, 45));
        p2 = new Tank(1180, 610, Math.PI, new Color(45, 170, 45));
        state = State.PLAYING;
    }

    private void generateWhiteMaze(double bp) {
        int rows = 8, cols = 14, cw = 85, ch = 75, ox = 50, oy = 60;
        Random r = new Random();
        walls.add(new Rectangle(ox, oy, cols*cw, 12));
        walls.add(new Rectangle(ox, oy+rows*ch, cols*cw+12, 12));
        walls.add(new Rectangle(ox, oy, 12, rows*ch));
        walls.add(new Rectangle(ox+cols*cw, oy, 12, rows*ch));

        for(int i=1; i<rows; i++) for(int j=1; j<cols; j++) {
            if(r.nextDouble() > bp) {
                if(r.nextBoolean()) walls.add(new Rectangle(ox+j*cw, oy+(i-1)*ch, 8, ch));
                else walls.add(new Rectangle(ox+(j-1)*cw, oy+i*ch, cw, 8));
            }
        }
        // Thêm Bom (Mines) vào mê cung
        for(int i=0; i<10; i++) {
            int tx = ox + (2+r.nextInt(cols-4))*cw + 40;
            int ty = oy + (2+r.nextInt(rows-4))*ch + 35;
            walls.add(new java.awt.geom.Ellipse2D.Double(tx-12, ty-12, 24, 24));
        }
        // Thêm chính xác 5 vật phẩm
        for(int i=0; i<5; i++) powerUps.add(PowerUpFactory.create(ox+r.nextInt(cols)*cw+40, oy+r.nextInt(rows)*ch+35));
    }

    @Override
    protected void updateGame() {
        if (state != State.PLAYING) {
            particles.forEach(Particle::update);
            particles.removeIf(p -> !p.isActive());
            return;
        }
        if (keys.contains(KeyEvent.VK_ESCAPE)) SceneManager.getInstance().switchScene(DashboardPanel.SCENE_NAME);
        
        if(keys.contains(KeyEvent.VK_W)) p1.move(true, walls);
        if(keys.contains(KeyEvent.VK_S)) p1.move(false, walls);
        if(keys.contains(KeyEvent.VK_A)) p1.rotate(true);
        if(keys.contains(KeyEvent.VK_D)) p1.rotate(false);
        if(keys.contains(KeyEvent.VK_SPACE)) p1.shoot();

        if(keys.contains(KeyEvent.VK_UP)) p2.move(true, walls);
        if(keys.contains(KeyEvent.VK_DOWN)) p2.move(false, walls);
        if(keys.contains(KeyEvent.VK_LEFT)) p2.rotate(true);
        if(keys.contains(KeyEvent.VK_RIGHT)) p2.rotate(false);
        if(keys.contains(KeyEvent.VK_ENTER)) p2.shoot();

        p1.update(); p2.update();
        powerUps.removeIf(pw -> {
            pw.update();
            if(p1.getBounds().intersects(pw.getBounds())) { pw.apply(p1); return true; }
            if(p2.getBounds().intersects(pw.getBounds())) { pw.apply(p2); return true; }
            return !pw.isActive();
        });
        checkCombat();
    }

    private void checkCombat() {
        for(Shape s : walls) {
            if(s instanceof java.awt.geom.Ellipse2D) {
                if(p1.getBounds().intersects(s.getBounds())) { explode(p1); winnerText = "GREEN FORCE VICTORIOUS"; }
                if(p2.getBounds().intersects(s.getBounds())) { explode(p2); winnerText = "RED FORCE VICTORIOUS"; }
            }
        }
        List<Bullet> all = new ArrayList<>(p1.getBullets());
        all.addAll(p2.getBullets());
        for(Bullet b : all) {
            b.checkWallCollision(walls);
            if(b.isActive() && b.getBounds().intersects(p1.getBounds())) {
                if(!p1.isShielded()) { explode(p1); winnerText = "GREEN UNIT ELIMINATED RED"; }
                b.setActive(false);
            }
            if(b.isActive() && b.getBounds().intersects(p2.getBounds())) {
                if(!p2.isShielded()) { explode(p2); winnerText = "RED UNIT ELIMINATED GREEN"; }
                b.setActive(false);
            }
        }
    }

    private void explode(Tank t) {
        for(int i=0; i<100; i++) particles.add(new Particle(t.getX(), t.getY()));
        state = State.RESULT;
    }

    @Override
    protected void renderGame(Graphics2D g) {
        if (bg != null) g.drawImage(bg, 0, 0, 1280, 720, null);
        else { g.setColor(new Color(245, 245, 245)); g.fillRect(0,0,1280,720); }

        if (state == State.PLAYING || state == State.RESULT) {
            // Vẽ ma trận trắng/xám hiện đại
            g.setColor(new Color(250, 250, 250, 200)); g.fillRect(50, 60, 1180, 600);
            for(Shape s : walls) {
                if(s instanceof java.awt.geom.Ellipse2D) { g.setColor(Color.BLACK); g.fill(s); g.setColor(Color.RED); g.draw(s); }
                else { g.setColor(new Color(40,40,40)); g.fill(s); }
            }
            powerUps.forEach(pw -> pw.render(g));
            p1.render(g); p2.render(g);
            particles.forEach(p -> p.draw(g));
        } 
        if (state != State.PLAYING) drawUI(g);
    }

    private void drawUI(Graphics2D g) {
        g.setColor(new Color(255, 255, 255, 190));
        g.fillRoundRect(290, 60, 700, 600, 40, 40);
        g.setColor(new Color(230, 126, 34)); g.setStroke(new BasicStroke(6));
        g.drawRoundRect(290, 60, 700, 600, 40, 40);
        
        g.setColor(Color.BLACK);
        if(state == State.BRIEFING) {
            drawC(g, "TACTICAL COMMAND BRIEFING", 130, new Font("Stencil", Font.BOLD, 42));
            g.setFont(new Font("Arial", Font.BOLD, 17));
            int y = 190;
            g.drawString("MISSION: Neutralize the opposing tank in the tactical maze.", 330, y);
            g.drawString("• CONTROLS P1: WASD keys to move, SPACE to fire burst.", 330, y+30);
            g.drawString("• CONTROLS P2: ARROW keys to move, ENTER to fire burst.", 330, y+60);
            g.drawString("• BALLISTICS: Bullets bounce off walls and last for 10 seconds.", 330, y+90);
            
            new SpeedPowerUp(360, y+140).render(g);
            g.drawString("LIGHTNING: Grants 2x movement speed for 10 seconds.", 400, y+145);
            new ShieldPowerUp(360, y+190).render(g);
            g.drawString("GUARDIAN SHIELD: Absorbs one lethal projectile.", 400, y+195);
            g.setColor(Color.BLACK); g.fillOval(350, y+230, 20, 20); g.setColor(Color.RED); g.drawOval(350, y+230, 20, 20);
            g.setColor(Color.BLACK); g.drawString("MINES: Avoid black spheres! They trigger instant explosion.", 400, y+245);
            g.drawString("NOTE: Supply items appear only during initial phase.", 330, y+290);
            
            g.setColor(new Color(192, 57, 43)); g.fill(btnReady);
            g.setColor(Color.WHITE); drawC(g, "ACCEPT MISSION", 620, new Font("Arial", Font.BOLD, 22));
        } else if(state == State.SELECTION) {
            drawC(g, "SELECT OPERATION LEVEL", 180, new Font("Stencil", Font.BOLD, 40));
            drawB(g, btnEasy, "RECRUIT (Easy Maze)", new Color(39, 174, 96));
            drawB(g, btnMed, "VETERAN (Normal Maze)", new Color(241, 196, 15));
            drawB(g, btnHard, "ELITE (Complex Maze)", new Color(192, 57, 43));
        } else {
            drawC(g, "MISSION REPORT", 200, new Font("Stencil", Font.BOLD, 55));
            g.setColor(new Color(192, 57, 43));
            drawC(g, winnerText, 350, new Font("Arial", Font.BOLD, 40));
            g.setColor(Color.DARK_GRAY);
            drawC(g, "CLICK ANYWHERE TO RE-DEPLOY", 500, new Font("Arial", Font.ITALIC, 22));
        }
    }
    private void drawC(Graphics2D g, String t, int y, Font f) {
        g.setFont(f); g.drawString(t, (1280 - g.getFontMetrics().stringWidth(t)) / 2, y);
    }
    private void drawB(Graphics2D g, Rectangle r, String t, Color c) {
        g.setColor(c); g.fillRoundRect(r.x, r.y, r.width, r.height, 20, 20);
        g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString(t, r.x + (r.width - g.getFontMetrics().stringWidth(t)) / 2, r.y + 45);
    }
}