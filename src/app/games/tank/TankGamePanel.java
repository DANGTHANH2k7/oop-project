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
    private enum State { BRIEFING, SELECTION, DEPLOYED, RESULT }
    private State state = State.BRIEFING;

    private BufferedImage bg;
    private Tank p1, p2;
    private List<Shape> walls = new ArrayList<>();
    private List<PowerUp> powerUps = new ArrayList<>();
    private List<Particle> particles = new ArrayList<>();
    private Set<Integer> keys = new HashSet<>();
    private String winnerText = "";
    
    private Rectangle btnReady = new Rectangle(540, 520, 200, 60);
    private Rectangle btnEasy = new Rectangle(200, 380, 250, 100);
    private Rectangle btnMed = new Rectangle(515, 380, 250, 100);
    private Rectangle btnHard = new Rectangle(830, 380, 250, 100);

    public TankGamePanel() {
        super(SCENE_NAME);
        bg = AssetLoader.loadImage("assets/images/tank/bg_battle.png");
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
                    if (btnEasy.contains(p)) initMission(0.65);
                    if (btnMed.contains(p)) initMission(0.35);
                    if (btnHard.contains(p)) initMission(0.15);
                } else if (state == State.RESULT) state = State.BRIEFING;
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                Point p = e.getPoint();
                boolean hover = (state == State.BRIEFING && btnReady.contains(p)) ||
                                (state == State.SELECTION && (btnEasy.contains(p) || btnMed.contains(p) || btnHard.contains(p)));
                setCursor(hover ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });
    }

    private void initMission(double wallProb) {
        walls.clear(); powerUps.clear(); particles.clear();
        generateConnectedMaze(wallProb);
        p1 = new Tank(100, 110, 0, new Color(200, 45, 45));
        p2 = new Tank(1180, 610, Math.PI, new Color(45, 180, 45));
        state = State.DEPLOYED;
    }

    private void generateConnectedMaze(double bp) {
        int rows = 8, cols = 14, cw = 85, ch = 75, ox = 50, oy = 60;
        Random r = new Random();
        walls.add(new Rectangle(ox, oy, cols*cw, 10)); // Top
        walls.add(new Rectangle(ox, oy+rows*ch, cols*cw+10, 10)); // Bottom
        walls.add(new Rectangle(ox, oy, 10, rows*ch)); // Left
        walls.add(new Rectangle(ox+cols*cw, oy, 10, rows*ch)); // Right

        for(int i=1; i<rows; i++) for(int j=1; j<cols; j++) {
            if(r.nextDouble() > bp) {
                if(r.nextBoolean()) walls.add(new Rectangle(ox+j*cw, oy+(i-1)*ch, 8, ch));
                else walls.add(new Rectangle(ox+(j-1)*cw, oy+i*ch, cw, 8));
            }
        }
        // Thêm Bom và Diamond
        for(int i=0; i<12; i++) {
            int tx = ox + (2+r.nextInt(cols-4))*cw + cw/2;
            int ty = oy + (2+r.nextInt(rows-4))*ch + ch/2;
            if(r.nextDouble() > 0.4) {
                Polygon p = new Polygon();
                p.addPoint(tx, ty-15); p.addPoint(tx+15, ty); p.addPoint(tx, ty+15); p.addPoint(tx-15, ty);
                walls.add(p);
            } else {
                walls.add(new java.awt.geom.Ellipse2D.Double(tx-12, ty-12, 24, 24));
            }
        }
        for(int i=0; i<4; i++) powerUps.add(PowerUpFactory.create(ox+r.nextInt(1000), oy+r.nextInt(600)));
    }

    @Override
    protected void updateGame() {
        if (state != State.DEPLOYED) return;
        if (keys.contains(KeyEvent.VK_ESCAPE)) SceneManager.getInstance().switchScene(DashboardPanel.SCENE_NAME);
        
        // P1: WASD
        if(keys.contains(KeyEvent.VK_W)) p1.move(true, walls);
        if(keys.contains(KeyEvent.VK_S)) p1.move(false, walls);
        if(keys.contains(KeyEvent.VK_A)) p1.rotate(true);
        if(keys.contains(KeyEvent.VK_D)) p1.rotate(false);
        if(keys.contains(KeyEvent.VK_SPACE)) p1.shoot();

        // P2: Arrows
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
        particles.forEach(Particle::update);
        particles.removeIf(p -> !p.isActive());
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
        for(int i=0; i<80; i++) particles.add(new Particle(t.getX(), t.getY()));
        state = State.RESULT;
    }

    @Override
    protected void renderGame(Graphics2D g) {
        if (bg != null) g.drawImage(bg, 0, 0, 1280, 720, null);
        if (state == State.DEPLOYED) {
            for(Shape s : walls) {
                if(s instanceof java.awt.geom.Ellipse2D) g.setColor(new Color(255, 50, 50)); 
                else if(s instanceof Polygon) g.setColor(new Color(0, 200, 255));
                else g.setColor(new Color(40, 40, 40));
                g.fill(s);
            }
            powerUps.forEach(pw -> pw.render(g));
            p1.render(g); p2.render(g);
            particles.forEach(p -> p.draw(g));
        } else drawFrostedGlass(g);
    }

    private void drawFrostedGlass(Graphics2D g) {
        g.setColor(new Color(255, 255, 255, 175));
        g.fillRoundRect(340, 140, 600, 440, 40, 40);
        g.setColor(new Color(230, 126, 34)); g.setStroke(new BasicStroke(6));
        g.drawRoundRect(340, 140, 600, 440, 40, 40);
        g.setColor(Color.BLACK);
        if(state == State.BRIEFING) {
            g.setFont(new Font("Stencil", Font.BOLD, 45)); g.drawString("TACTICAL BRIEFING", 415, 210);
            g.setFont(new Font("Arial", Font.BOLD, 19));
            g.drawString("• RED (WASD) | GREEN (Arrows)", 380, 275);
            g.drawString("• Cyan Diamond: Bullets Bounce", 380, 310);
            g.drawString("• Red Circles: DEADLY BOMBS (Danger!)", 380, 345);
            g.drawString("• Cyan Circle: Speed (10s) | Blue Box: Shield (10s)", 380, 380);
            g.setColor(new Color(192, 57, 43)); g.fill(btnReady);
            g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.BOLD, 24));
            g.drawString("READY TO DEPLOY", 535, 558);
        } else if(state == State.SELECTION) {
            g.setFont(new Font("Stencil", Font.BOLD, 40)); g.drawString("SELECT STRATEGY", 445, 220);
            drawB(g, btnEasy, "RECRUIT", new Color(39, 174, 96));
            drawB(g, btnMed, "VETERAN", new Color(241, 196, 15));
            drawB(g, btnHard, "ELITE", new Color(192, 57, 43));
        } else {
            g.setFont(new Font("Stencil", Font.BOLD, 40)); g.drawString("MISSION REPORT", 465, 250);
            g.setFont(new Font("Arial", Font.BOLD, 26));
            g.drawString(winnerText, 640 - g.getFontMetrics().stringWidth(winnerText)/2, 350);
            g.setFont(new Font("Arial", Font.ITALIC, 20)); g.drawString("CLICK TO RE-ASSIGN", 535, 460);
        }
    }
    private void drawB(Graphics2D g, Rectangle r, String t, Color c) {
        g.setColor(c); g.fillRoundRect(r.x, r.y, r.width, r.height, 20, 20);
        g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.BOLD, 22));
        g.drawString(t, r.x + (r.width - g.getFontMetrics().stringWidth(t))/2, r.y + 58);
    }
}