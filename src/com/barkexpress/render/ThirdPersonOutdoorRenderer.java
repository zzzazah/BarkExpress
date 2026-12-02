package com.barkexpress.render;

import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import com.barkexpress.core.GameController;
import com.barkexpress.entities.*;
import com.barkexpress.gameplay.GroceryOrder;
import com.barkexpress.gameplay.Interactable;
import com.barkexpress.gps.GPSNavigator;
import com.barkexpress.world.CustomerHouse;
import com.barkexpress.world.GroceryMarket;

public class ThirdPersonOutdoorRenderer extends CameraRenderer {
    private final Software3DEngine engine = new Software3DEngine();
    private double smoothCamX = 900.0;
    private double smoothCamY = 995.0;
    private double smoothHeading = -Math.PI / 2.0;
    private boolean initialized = false;

    @Override
    public void render(Graphics2D g2d, int width, int height, GameController controller) {
        PlayerCharacter player = controller.getPlayer();
        double targetHeading = player.getFacingAngle();

        double speedFactor = Math.abs(player.getScooter().getSpeed()) / player.getScooter().getMaxSpeed();
        double followDist = 96.0 + speedFactor * 28.0;
        double desiredCamX = player.getX() - Math.cos(targetHeading) * followDist;
        double desiredCamY = player.getY() - Math.sin(targetHeading) * followDist;

        if (!initialized) {
            smoothCamX = desiredCamX;
            smoothCamY = desiredCamY;
            smoothHeading = targetHeading;
            initialized = true;
        } else {
            smoothCamX += (desiredCamX - smoothCamX) * 0.20;
            smoothCamY += (desiredCamY - smoothCamY) * 0.20;
            double angleDiff = targetHeading - smoothHeading;
            while (angleDiff > Math.PI) angleDiff -= 2 * Math.PI;
            while (angleDiff < -Math.PI) angleDiff += 2 * Math.PI;
            smoothHeading += angleDiff * 0.18;
        }

        double timeSec = System.nanoTime() / 1_000_000_000.0;

        // 1. Render True 3D Pixel-Buffer Twilight Sky + Textured Roads, Sidewalks & Ground
        engine.beginFrame(width, height, smoothCamX, smoothCamY, 84.0, smoothHeading);
        engine.renderSkyAndTerrain(controller.getTownWorld(), timeSec);
        g2d.drawImage(engine.getFrameBuffer(), 0, 0, null);

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int horizon = engine.getHorizonY();

        // 2. Distant "BARKWOOD" Hillside & Horizon Ridge (nod to CAPYWOOD hill in reference)
        int hillBaseX = ((int) (width * 0.28 - smoothHeading * 240) % (width + 540) + (width + 540)) % (width + 540) - 270;
        g2d.setColor(new Color(92, 62, 54));
        g2d.fillPolygon(
            new int[]{hillBaseX - 180, hillBaseX - 40, hillBaseX + 190, hillBaseX + 360},
            new int[]{horizon, horizon - 92, horizon - 86, horizon}, 4
        );
        g2d.setColor(new Color(68, 92, 58));
        g2d.fillPolygon(
            new int[]{hillBaseX + 240, hillBaseX + 490, hillBaseX + 780},
            new int[]{horizon, horizon - 58, horizon}, 3
        );
        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2d.setColor(new Color(245, 232, 214));
        g2d.drawString("BARKWOOD", hillBaseX + 16, horizon - 30);

        // 3. Depth-Sorted 3D Buildings, Storefronts, Trees, Streetlamps & Customers
        List<GameObject> visible = new ArrayList<>(controller.getTownWorld().getEntities());
        visible.sort(Comparator.comparingDouble((GameObject o) -> engine.getDepth(o.getX(), o.getY())).reversed());
        for (GameObject obj : visible) {
            if (obj instanceof GroceryMarket gm) {
                gm.render3D(g2d, engine);
            } else if (obj instanceof CustomerHouse ch) {
                ch.render3D(g2d, engine);
            } else if (obj instanceof EnvironmentProp ep) {
                ep.render3D(g2d, engine);
            } else if (obj instanceof Customer cust) {
                cust.render3D(g2d, engine);
            }
        }

        // 4. Glowing Yellow Cylindrical Entry Beacon (Reference Storefront/Porch Mat)
        if (controller.getGpsNavigator().getPhoneScreen() == GPSNavigator.PhoneScreen.NAVIGATION_MAP) {
            double destX = controller.getGpsNavigator().getDestX();
            double destY = controller.getGpsNavigator().getDestY();
            renderGlowingBeaconCylinder(g2d, destX, destY, timeSec);
        }

        // 5. Third-Person Helmeted Bulldog on Bark Express Scooter
        CameraProjection uiProj = new CameraProjection(width, height, smoothCamX, smoothCamY, smoothHeading);
        player.render(g2d, uiProj);

        // 6. Top-Left HUD & Controls Card
        renderTopLeftHUD(g2d, controller);

        // 7. Context Interaction Prompt ("Press [E] to enter")
        Interactable near = controller.getCurrentInteractable();
        if (near != null) {
            String prompt = near.getInteractionPrompt();
            g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
            FontMetrics fm = g2d.getFontMetrics();
            int bw = fm.stringWidth(prompt) + 36;
            int bx = width / 2 - bw / 2;
            int by = height - 86;
            g2d.setColor(new Color(24, 26, 32, 225));
            g2d.fillRoundRect(bx, by, bw, 38, 12, 12);
            g2d.setColor(Color.WHITE);
            g2d.drawString(prompt, bx + 18, by + 25);
        }

        // 8. Persistent Bottom-Right Interactive Smartphone HUD
        controller.getGpsNavigator().renderPhoneHUD(
            g2d, width, height, player.getX(), player.getY(), targetHeading,
            controller.getOrderManager().getActiveOrder()
        );
    }

    private void renderGlowingBeaconCylinder(Graphics2D g2d, double wx, double wy, double timeSec) {
        double depth = engine.getDepth(wx, wy);
        if (depth < 24.0 || depth > 1600.0) return;
        Point basePt = engine.projectPoint(wx, wy, 0);
        Point topPt = engine.projectPoint(wx, wy, 76);
        if (basePt == null || topPt == null) return;

        int pulse = (int) (Math.sin(timeSec * 4.5) * 4);
        int rx = Math.max(16, (int) (24000.0 / depth) + pulse);
        int ry = Math.max(8, rx / 2);
        int beamH = Math.max(22, basePt.y - topPt.y);

        GradientPaint beamGrad = new GradientPaint(
            0, basePt.y - beamH, new Color(255, 228, 72, 28),
            0, basePt.y, new Color(255, 224, 56, 165)
        );
        g2d.setPaint(beamGrad);
        g2d.fillRect(basePt.x - rx, basePt.y - beamH, rx * 2, beamH);

        g2d.setColor(new Color(255, 232, 84, 220));
        g2d.fillOval(basePt.x - rx, basePt.y - ry / 2, rx * 2, ry);
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawOval(basePt.x - rx, basePt.y - ry / 2, rx * 2, ry);
        g2d.setStroke(new BasicStroke(1f));
    }

    private void renderTopLeftHUD(Graphics2D g2d, GameController controller) {
        PlayerCharacter player = controller.getPlayer();
        GroceryOrder order = controller.getOrderManager().getActiveOrder();

        g2d.setColor(new Color(24, 26, 32, 220));
        g2d.fillRoundRect(18, 18, 375, 134, 14, 14);
        g2d.setColor(new Color(255, 255, 255, 55));
        g2d.drawRoundRect(18, 18, 375, 134, 14, 14);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("Driver: " + player.getName() + "   |   Coins: " + player.getCoins() + "   |   Streak: x" + controller.getDeliveryStreak(), 32, 42);

        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.setColor(new Color(210, 215, 225));
        g2d.drawString("Deliveries: " + player.getCompletedDeliveries() + " / " + controller.getTargetDeliveries() + "   |   [ESC] Pause", 32, 62);

        if (controller.getGpsNavigator().getPhoneScreen() != GPSNavigator.PhoneScreen.NAVIGATION_MAP) {
            g2d.setColor(new Color(245, 176, 65));
            g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2d.drawString("Open BarkExpress on your phone [P] for orders!", 32, 84);
        } else if (order != null) {
            boolean ready = order.isShoppingComplete(player.getInventory()) && controller.isCheckedOutAtCashier();
            g2d.setColor(ready ? new Color(88, 214, 141) : new Color(245, 176, 65));
            g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
            String task = ready
                ? "Deliver to " + order.getDeliveryHouse().getAddress()
                : "Shop & Checkout at " + order.getTargetMarket().getBuildingName();
            g2d.drawString(task, 32, 84);
        }

        g2d.setColor(new Color(170, 178, 190));
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2d.drawString("[WASD] Drive  [SPACE] Brake  [SHIFT] Drift  [H] Horn", 32, 110);
        g2d.drawString("[P] Phone App   [E] Interact   [M] Full Town Map", 32, 128);
    }
}