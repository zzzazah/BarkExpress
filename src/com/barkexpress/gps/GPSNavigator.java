package com.barkexpress.gps;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import com.barkexpress.assets.SoundEffects;
import com.barkexpress.gameplay.GroceryItem;
import com.barkexpress.gameplay.GroceryOrder;

public class GPSNavigator {
    public enum PhoneScreen {
        APP_HOME,
        INCOMING_ORDER,
        NAVIGATION_MAP
    }

    private final TownRoadGraph roadGraph;
    private final Pathfinder pathfinder;
    private List<RoadNode> route = new ArrayList<>();
    private double destX;
    private double destY;
    private String destLabel = "Open BarkExpress App";
    private boolean offRoute = false;
    private double rerouteCooldown = 0.0;

    private PhoneScreen phoneScreen = PhoneScreen.APP_HOME;
    private double offerTimer = 25.0;
    private final double maxOfferTime = 25.0;

    // Clickable hitboxes inside the smartphone HUD
    private Rectangle phoneBounds = new Rectangle();
    private Rectangle appIconBounds = new Rectangle();
    private Rectangle acceptBtnBounds = new Rectangle();
    private Rectangle skipBtnBounds = new Rectangle();

    public GPSNavigator(TownRoadGraph roadGraph) {
        this.roadGraph = roadGraph;
        this.pathfinder = new AStarPathfinder();
    }

    public PhoneScreen getPhoneScreen() { return phoneScreen; }

    public void showAppHome() {
        this.phoneScreen = PhoneScreen.APP_HOME;
        this.destLabel = "Open BarkExpress App";
    }

    public void presentIncomingOrder() {
        this.phoneScreen = PhoneScreen.INCOMING_ORDER;
        this.offerTimer = maxOfferTime;
        SoundEffects.playOrderAlert();
    }

    public void setDestination(double px, double py, double dx, double dy, String label) {
        this.destX = dx;
        this.destY = dy;
        this.destLabel = label;
        this.phoneScreen = PhoneScreen.NAVIGATION_MAP;
        recalculate(px, py);
    }

    public void recalculate(double px, double py) {
        RoadNode start = roadGraph.findNearestNode(px, py);
        RoadNode goal = roadGraph.findNearestNode(destX, destY);
        this.route = new ArrayList<>(pathfinder.findShortestPath(start, goal));
    }

    public boolean update(double px, double py, double dt) {
        if (phoneScreen == PhoneScreen.INCOMING_ORDER) {
            offerTimer -= dt;
            if (offerTimer <= 0) {
                offerTimer = maxOfferTime;
                return true; // Signals controller to auto-cycle to a fresh order
            }
            return false;
        }

        if (phoneScreen != PhoneScreen.NAVIGATION_MAP || route.isEmpty()) return false;

        if (rerouteCooldown > 0) rerouteCooldown -= dt;

        while (route.size() > 1 && Math.hypot(px - route.get(0).getX(), py - route.get(0).getY()) < 95.0) {
            route.remove(0);
        }

        RoadNode next = route.get(0);
        double distToNext = Math.hypot(px - next.getX(), py - next.getY());
        if (distToNext > 680.0 && rerouteCooldown <= 0) {
            offRoute = true;
            rerouteCooldown = 2.5;
            SoundEffects.playReroute();
            recalculate(px, py);
        } else if (distToNext < 520.0) {
            offRoute = false;
        }
        return false;
    }

    public double getRemainingDistance(double px, double py) {
        double total = 0.0;
        double cx = px, cy = py;
        for (RoadNode n : route) {
            total += Math.hypot(n.getX() - cx, n.getY() - cy);
            cx = n.getX();
            cy = n.getY();
        }
        total += Math.hypot(destX - cx, destY - cy);
        return total / 10.0;
    }

    public String getNextDirection(double px, double py, double heading) {
        if (route.isEmpty()) return "Arrive at " + destLabel;
        double tx = route.get(0).getX();
        double ty = route.get(0).getY();
        if (Math.hypot(px - tx, py - ty) < 90.0 && route.size() == 1) {
            tx = destX;
            ty = destY;
        }
        double targetAngle = Math.atan2(ty - py, tx - px);
        double diff = targetAngle - heading;
        while (diff > Math.PI) diff -= 2 * Math.PI;
        while (diff < -Math.PI) diff += 2 * Math.PI;

        if (Math.abs(diff) < 0.45) return "Go Straight";
        if (Math.abs(diff) > 2.4) return "Make a U-Turn";
        return diff < 0 ? "Turn Left" : "Turn Right";
    }

    public Rectangle getPhoneBounds() { return phoneBounds; }
    public Rectangle getAppIconBounds() { return appIconBounds; }
    public Rectangle getAcceptBtnBounds() { return acceptBtnBounds; }
    public Rectangle getSkipBtnBounds() { return skipBtnBounds; }
    public List<RoadNode> getRoute() { return route; }
    public double getDestX() { return destX; }
    public double getDestY() { return destY; }
    public String getDestLabel() { return destLabel; }
    public boolean isOffRoute() { return offRoute; }

    public void renderPhoneHUD(Graphics2D g2d, int screenW, int screenH, double px, double py, double heading, GroceryOrder pendingOrder) {
        int pw = 236;
        int ph = 324;
        int x = screenW - pw - 20;
        int y = screenH - ph - 18;
        phoneBounds = new Rectangle(x, y, pw, ph);

        // Smartphone Outer Frame + Notch
        g2d.setColor(new Color(26, 28, 34));
        g2d.fillRoundRect(x, y, pw, ph, 28, 28);
        g2d.setColor(new Color(95, 102, 115));
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(x, y, pw, ph, 28, 28);
        g2d.setStroke(new BasicStroke(1f));

        // Status Bar
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 10));
        g2d.drawString("09:42", x + 18, y + 18);
        g2d.setColor(Color.BLACK);
        g2d.fillRoundRect(x + pw / 2 - 28, y + 7, 56, 12, 8, 8);

        int sx = x + 10;
        int sy = y + 24;
        int sw = pw - 20;
        int sh = ph - 36;

        if (phoneScreen == PhoneScreen.APP_HOME) {
            renderAppHomeScreen(g2d, sx, sy, sw, sh);
        } else if (phoneScreen == PhoneScreen.INCOMING_ORDER && pendingOrder != null) {
            renderIncomingOrderScreen(g2d, sx, sy, sw, sh, pendingOrder);
        } else {
            renderNavigationScreen(g2d, sx, sy, sw, sh, px, py, heading);
        }
    }

    private void renderAppHomeScreen(Graphics2D g2d, int sx, int sy, int sw, int sh) {
        // Cozy blurred wallpaper
        GradientPaint wp = new GradientPaint(sx, sy, new Color(118, 168, 214), sx, sy + sh, new Color(242, 198, 148));
        g2d.setPaint(wp);
        g2d.fillRoundRect(sx, sy, sw, sh, 18, 18);

        // BarkExpress App Icon
        int iconSize = 58;
        int ix = sx + 22;
        int iy = sy + 28;
        appIconBounds = new Rectangle(ix - 6, iy - 6, iconSize + 12, iconSize + 28);

        g2d.setColor(new Color(219, 68, 55));
        g2d.fillRoundRect(ix, iy, iconSize, iconSize, 16, 16);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2d.drawString("BARK", ix + 13, iy + 27);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 9));
        g2d.drawString("Express", ix + 11, iy + 40);

        // Red Notification Badge "1"
        g2d.setColor(new Color(255, 59, 48));
        g2d.fillOval(ix + iconSize - 12, iy - 6, 20, 20);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2d.drawString("1", ix + iconSize - 5, iy + 8);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2d.drawString("BarkExpress", ix - 4, iy + iconSize + 14);

        // Helper hint card
        g2d.setColor(new Color(24, 26, 32, 200));
        g2d.fillRoundRect(sx + 12, sy + sh - 78, sw - 24, 58, 12, 12);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2d.drawString("New job available!", sx + 22, sy + sh - 54);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2d.drawString("Click phone or press [P]", sx + 22, sy + sh - 36);
    }

    private void renderIncomingOrderScreen(Graphics2D g2d, int sx, int sy, int sw, int sh, GroceryOrder order) {
        g2d.setColor(new Color(248, 249, 251));
        g2d.fillRoundRect(sx, sy, sw, sh, 18, 18);

        // Red BarkExpress App Header
        g2d.setColor(new Color(219, 68, 55));
        g2d.fillRoundRect(sx, sy, sw, 42, 18, 18);
        g2d.fillRect(sx, sy + 20, sw, 22);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2d.drawString("BarkExpress  •  New Order", sx + 14, sy + 26);

        // Payout & Offer Countdown Bar
        g2d.setColor(new Color(34, 38, 46));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 24));
        g2d.drawString("+" + order.getRewardCoins() + " Coins", sx + 48, sy + 76);

        int barW = sw - 28;
        g2d.setColor(new Color(220, 224, 230));
        g2d.fillRoundRect(sx + 14, sy + 86, barW, 7, 4, 4);
        g2d.setColor(new Color(219, 68, 55));
        int fillW = (int) (barW * Math.max(0.0, offerTimer / maxOfferTime));
        g2d.fillRoundRect(sx + 14, sy + 86, fillW, 7, 4, 4);

        // Market, House & Grocery List
        g2d.setColor(new Color(60, 66, 76));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2d.drawString("Shop: " + order.getTargetMarket().getBuildingName(), sx + 14, sy + 114);
        g2d.drawString("Deliver: " + order.getDeliveryHouse().getAddress(), sx + 14, sy + 130);

        g2d.setFont(new Font("SansSerif", Font.PLAIN, 11));
        int iy = sy + 150;
        for (GroceryItem item : order.getRequiredItems()) {
            g2d.drawString("• " + item.getName(), sx + 18, iy);
            iy += 16;
        }

        // Skip & Accept Buttons (matching reference phone UI!)
        int btnY = sy + sh - 46;
        skipBtnBounds = new Rectangle(sx + 12, btnY, 84, 34);
        acceptBtnBounds = new Rectangle(sx + 104, btnY, 100, 34);

        g2d.setColor(new Color(230, 233, 238));
        g2d.fillRoundRect(skipBtnBounds.x, skipBtnBounds.y, skipBtnBounds.width, skipBtnBounds.height, 14, 14);
        g2d.setColor(new Color(60, 66, 76));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString("Skip", skipBtnBounds.x + 28, skipBtnBounds.y + 22);

        g2d.setColor(new Color(219, 68, 55));
        g2d.fillRoundRect(acceptBtnBounds.x, acceptBtnBounds.y, acceptBtnBounds.width, acceptBtnBounds.height, 14, 14);
        g2d.setColor(Color.WHITE);
        g2d.drawString("Accept [P]", acceptBtnBounds.x + 18, acceptBtnBounds.y + 22);
    }

    private void renderNavigationScreen(Graphics2D g2d, int sx, int sy, int sw, int sh, double px, double py, double heading) {
        g2d.setColor(new Color(236, 233, 226));
        g2d.fillRoundRect(sx, sy, sw, sh, 18, 18);

        // Top Waze-style Turn Header
        g2d.setColor(offRoute ? new Color(230, 126, 34) : new Color(52, 152, 219));
        g2d.fillRoundRect(sx + 6, sy + 6, sw - 12, 48, 12, 12);
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 13));
        String dirText = offRoute ? "OFF ROUTE - REROUTING!" : getNextDirection(px, py, heading);
        g2d.drawString(dirText, sx + 14, sy + 26);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2d.drawString(String.format("%.0f m -> %s", getRemainingDistance(px, py), destLabel), sx + 14, sy + 44);

        int mx = sx + 6;
        int my = sy + 60;
        int mw = sw - 12;
        int mh = sh - 88;
        Shape oldClip = g2d.getClip();
        g2d.setClip(mx, my, mw, mh);

        g2d.setColor(new Color(238, 235, 228));
        g2d.fillRect(mx, my, mw, mh);

        double zoom = 0.22;
        int cx = mx + mw / 2;
        int cy = my + mh / 2;

        g2d.setStroke(new BasicStroke(7f));
        g2d.setColor(new Color(180, 185, 195));
        for (RoadNode a : roadGraph.getNodes()) {
            for (RoadNode b : a.getNeighbors()) {
                int ax = cx + (int) ((a.getX() - px) * zoom);
                int ay = cy + (int) ((a.getY() - py) * zoom);
                int bx = cx + (int) ((b.getX() - px) * zoom);
                int by = cy + (int) ((b.getY() - py) * zoom);
                g2d.drawLine(ax, ay, bx, by);
            }
        }

        g2d.setStroke(new BasicStroke(4f));
        g2d.setColor(new Color(140, 82, 255));
        int prevX = cx, prevY = cy;
        for (RoadNode n : route) {
            int nx = cx + (int) ((n.getX() - px) * zoom);
            int ny = cy + (int) ((n.getY() - py) * zoom);
            g2d.drawLine(prevX, prevY, nx, ny);
            prevX = nx;
            prevY = ny;
        }
        int dx = cx + (int) ((destX - px) * zoom);
        int dy = cy + (int) ((destY - py) * zoom);
        g2d.drawLine(prevX, prevY, dx, dy);

        g2d.setColor(new Color(231, 76, 60));
        g2d.fillOval(dx - 6, dy - 6, 12, 12);

        g2d.setColor(new Color(46, 204, 113));
        int tipX = cx + (int) (Math.cos(heading) * 10);
        int tipY = cy + (int) (Math.sin(heading) * 10);
        g2d.fillOval(cx - 5, cy - 5, 10, 10);
        g2d.drawLine(cx, cy, tipX, tipY);

        g2d.setClip(oldClip);
        g2d.setStroke(new BasicStroke(1f));

        g2d.setColor(new Color(60, 66, 76));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2d.drawString("[M] Expand Full Town Map", sx + 34, sy + sh - 8);
    }
}