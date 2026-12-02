package com.barkexpress.core;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import com.barkexpress.gps.GPSNavigator;
import com.barkexpress.gps.RoadNode;
import com.barkexpress.world.CustomerHouse;
import com.barkexpress.world.GroceryMarket;

public class GamePanel extends JPanel implements ActionListener, KeyListener, MouseListener {
    private final GameController controller;
    private final Runnable onStateChanged;
    private final Timer gameTimer;
    private long lastTickNanos;

    public GamePanel(GameController controller, Runnable onStateChanged) {
        this.controller = controller;
        this.onStateChanged = onStateChanged;
        setPreferredSize(new Dimension(1280, 720));
        setFocusable(true);
        addKeyListener(this);
        addMouseListener(this);

        this.lastTickNanos = System.nanoTime();
        this.gameTimer = new Timer(16, this);
        this.gameTimer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        long now = System.nanoTime();
        double dt = Math.min(0.05, (now - lastTickNanos) / 1_000_000_000.0);
        lastTickNanos = now;

        GameState before = controller.getState();
        controller.update(dt);
        if (controller.getState() != before && onStateChanged != null) {
            onStateChanged.run();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        controller.getActiveRenderer().render(g2d, w, h, controller);

        if (controller.getState() == GameState.FULL_MAP) {
            renderFullTownMapOverlay(g2d, w, h);
        }

        String banner = controller.getStatusBanner();
        if (banner != null && !banner.isEmpty()) {
            g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
            int bw = g2d.getFontMetrics().stringWidth(banner) + 32;
            g2d.setColor(new Color(24, 26, 32, 230));
            g2d.fillRoundRect(w / 2 - bw / 2, 24, bw, 36, 12, 12);
            g2d.setColor(new Color(247, 201, 72));
            g2d.drawString(banner, w / 2 - bw / 2 + 16, 47);
        }
    }

    private void renderFullTownMapOverlay(Graphics2D g2d, int w, int h) {
        g2d.setColor(new Color(20, 24, 30, 210));
        g2d.fillRect(0, 0, w, h);

        int mw = 740;
        int mh = 560;
        int mx = w / 2 - mw / 2;
        int my = h / 2 - mh / 2;

        g2d.setColor(new Color(238, 234, 226));
        g2d.fillRoundRect(mx, my, mw, mh, 20, 20);
        g2d.setColor(new Color(43, 33, 30));
        g2d.setStroke(new BasicStroke(3f));
        g2d.drawRoundRect(mx, my, mw, mh, 20, 20);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2d.drawString("Bark Express — Full Town GPS Map  ([M] or [ESC] to Close)", mx + 24, my + 34);

        double scale = 0.28;
        int ox = mx + 120;
        int oy = my + 55;

        g2d.setStroke(new BasicStroke(10f));
        g2d.setColor(new Color(170, 175, 185));
        for (RoadNode a : controller.getTownWorld().getRoadGraph().getNodes()) {
            for (RoadNode b : a.getNeighbors()) {
                g2d.drawLine(
                    ox + (int) (a.getX() * scale), oy + (int) (a.getY() * scale),
                    ox + (int) (b.getX() * scale), oy + (int) (b.getY() * scale)
                );
            }
        }

        g2d.setStroke(new BasicStroke(5f));
        g2d.setColor(new Color(140, 82, 255));
        int px = ox + (int) (controller.getPlayer().getX() * scale);
        int py = oy + (int) (controller.getPlayer().getY() * scale);
        int prevX = px, prevY = py;
        for (RoadNode n : controller.getGpsNavigator().getRoute()) {
            int nx = ox + (int) (n.getX() * scale);
            int ny = oy + (int) (n.getY() * scale);
            g2d.drawLine(prevX, prevY, nx, ny);
            prevX = nx;
            prevY = ny;
        }
        int dx = ox + (int) (controller.getGpsNavigator().getDestX() * scale);
        int dy = oy + (int) (controller.getGpsNavigator().getDestY() * scale);
        g2d.drawLine(prevX, prevY, dx, dy);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
        for (GroceryMarket m : controller.getTownWorld().getMarkets()) {
            int bx = ox + (int) (m.getX() * scale);
            int by = oy + (int) (m.getY() * scale);
            g2d.setColor(new Color(39, 174, 96));
            g2d.fillRect(bx - 8, by - 8, 16, 16);
            g2d.setColor(Color.BLACK);
            g2d.drawString(m.getBuildingName(), bx - 20, by - 12);
        }

        for (CustomerHouse ch : controller.getTownWorld().getHouses()) {
            int hx = ox + (int) (ch.getX() * scale);
            int hy = oy + (int) (ch.getY() * scale);
            g2d.setColor(new Color(231, 76, 60));
            g2d.fillOval(hx - 7, hy - 7, 14, 14);
            g2d.setColor(Color.BLACK);
            g2d.drawString(ch.getAddress(), hx - 18, hy + 18);
        }

        g2d.setColor(new Color(52, 152, 219));
        g2d.fillOval(px - 8, py - 8, 16, 16);
        g2d.setColor(Color.BLACK);
        g2d.drawString("YOU", px - 10, py - 12);
        g2d.setStroke(new BasicStroke(1f));
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        controller.setKeyPressed(code, true);

        if (code == KeyEvent.VK_P) {
            controller.handlePhoneActionKey();
        } else if (code == KeyEvent.VK_E) {
            controller.handleActionKey();
        } else if (code == KeyEvent.VK_M) {
            controller.toggleFullMap();
        } else if (code == KeyEvent.VK_ESCAPE) {
            if (controller.getState() == GameState.FULL_MAP) {
                controller.toggleFullMap();
            } else {
                controller.togglePause();
            }
        }
        if (onStateChanged != null) onStateChanged.run();
    }

    @Override
    public void keyReleased(KeyEvent e) {
        controller.setKeyPressed(e.getKeyCode(), false);
    }

    @Override
    public void keyTyped(KeyEvent e) { }

    @Override
    public void mouseClicked(MouseEvent e) {
        requestFocusInWindow();
        Point click = e.getPoint();
        GPSNavigator gps = controller.getGpsNavigator();

        if (controller.getState() == GameState.OUTDOOR_DRIVING && gps.getPhoneBounds().contains(click)) {
            if (gps.getPhoneScreen() == GPSNavigator.PhoneScreen.APP_HOME) {
                gps.presentIncomingOrder();
            } else if (gps.getPhoneScreen() == GPSNavigator.PhoneScreen.INCOMING_ORDER) {
                if (gps.getAcceptBtnBounds().contains(click)) {
                    controller.acceptCurrentOrder();
                } else if (gps.getSkipBtnBounds().contains(click)) {
                    controller.skipCurrentOrder();
                }
            } else if (gps.getPhoneScreen() == GPSNavigator.PhoneScreen.NAVIGATION_MAP) {
                controller.toggleFullMap();
            }
            if (onStateChanged != null) onStateChanged.run();
        } else if (controller.getState() == GameState.FULL_MAP) {
            controller.toggleFullMap();
            if (onStateChanged != null) onStateChanged.run();
        }
    }

    @Override public void mousePressed(MouseEvent e) { }
    @Override public void mouseReleased(MouseEvent e) { }
    @Override public void mouseEntered(MouseEvent e) { }
    @Override public void mouseExited(MouseEvent e) { }
}