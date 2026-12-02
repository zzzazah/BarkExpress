package com.barkexpress.render;

import java.awt.*;
import java.awt.image.BufferedImage;
import com.barkexpress.assets.SpriteManager;
import com.barkexpress.core.GameController;
import com.barkexpress.gameplay.*;
import com.barkexpress.world.StoreLayout;

public class FirstPersonStoreRenderer extends CameraRenderer {

    @Override
    public void render(Graphics2D g2d, int width, int height, GameController controller) {
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        StoreLayout store = controller.getActiveMarket().getStoreLayout();
        double px = controller.getIndoorX();
        double py = controller.getIndoorY();
        double angle = controller.getIndoorAngle();

        GradientPaint ceilingGrad = new GradientPaint(0, 0, new Color(214, 224, 232), 0, height / 2f, new Color(242, 238, 228));
        g2d.setPaint(ceilingGrad);
        g2d.fillRect(0, 0, width, height / 2);

        GradientPaint floorGrad = new GradientPaint(0, height / 2f, new Color(224, 214, 196), 0, height, new Color(245, 238, 224));
        g2d.setPaint(floorGrad);
        g2d.fillRect(0, height / 2, width, height / 2);

        int numRays = 240;
        int stripW = (int) Math.ceil((double) width / numRays);
        double fov = Math.toRadians(66);

        for (int i = 0; i < numRays; i++) {
            double rayAngle = (angle - fov / 2.0) + ((double) i / numRays) * fov;
            double rayDirX = Math.cos(rayAngle);
            double rayDirY = Math.sin(rayAngle);

            int mapX = (int) px;
            int mapY = (int) py;
            double deltaDistX = (rayDirX == 0) ? 1e30 : Math.abs(1.0 / rayDirX);
            double deltaDistY = (rayDirY == 0) ? 1e30 : Math.abs(1.0 / rayDirY);

            int stepX = rayDirX < 0 ? -1 : 1;
            int stepY = rayDirY < 0 ? -1 : 1;
            double sideDistX = rayDirX < 0 ? (px - mapX) * deltaDistX : (mapX + 1.0 - px) * deltaDistX;
            double sideDistY = rayDirY < 0 ? (py - mapY) * deltaDistY : (mapY + 1.0 - py) * deltaDistY;

            int hitWall = 0;
            int side = 0;
            int steps = 0;
            while (hitWall == 0 && steps < 25) {
                steps++;
                if (sideDistX < sideDistY) {
                    sideDistX += deltaDistX;
                    mapX += stepX;
                    side = 0;
                } else {
                    sideDistY += deltaDistY;
                    mapY += stepY;
                    side = 1;
                }
                hitWall = store.getCell(mapX, mapY);
            }

            double perpDist = (side == 0) ? (sideDistX - deltaDistX) : (sideDistY - deltaDistY);
            perpDist = Math.max(0.15, perpDist * Math.cos(rayAngle - angle));

            double wallX = (side == 0) ? (py + perpDist * rayDirY) : (px + perpDist * rayDirX);
            wallX -= Math.floor(wallX);

            BufferedImage tex = getWallTexture(hitWall);
            int texX = Math.max(0, Math.min(tex.getWidth() - 1, (int) (wallX * tex.getWidth())));

            int lineHeight = (int) (height / perpDist);
            int drawStart = -lineHeight / 2 + height / 2;
            int drawEnd = lineHeight / 2 + height / 2;

            int rx = i * stripW;
            g2d.drawImage(tex, rx, drawStart, rx + stripW, drawEnd, texX, 0, texX + 1, tex.getHeight(), null);

            if (side == 1) {
                g2d.setColor(new Color(46, 34, 31, 45));
                g2d.fillRect(rx, Math.max(0, drawStart), stripW, Math.min(height, drawEnd) - Math.max(0, drawStart));
            }
        }

        // First-Person Center Reticle
        g2d.setColor(new Color(46, 34, 31, 190));
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawOval(width / 2 - 9, height / 2 - 9, 18, 18);
        g2d.setStroke(new BasicStroke(1f));

        // Top-Left Store Banner
        g2d.setColor(new Color(252, 245, 228, 240));
        g2d.fillRoundRect(18, 18, 415, 58, 16, 16);
        g2d.setColor(new Color(46, 34, 31));
        g2d.setStroke(new BasicStroke(2.2f));
        g2d.drawRoundRect(18, 18, 415, 58, 16, 16);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2d.drawString("Inside " + controller.getActiveMarket().getBuildingName(), 34, 43);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.drawString("W/S: Walk  |  A/D: Turn  |  E: Pick Item / Checkout / Exit", 34, 63);
        g2d.setStroke(new BasicStroke(1f));

        renderShoppingList(g2d, height, controller);

        ShelfProduct frontProd = store.findProductInFront(px, py, angle);
        if (frontProd != null) {
            renderProductInspectionCard(g2d, width, height, frontProd, controller);
        } else if (store.isFacingCashier(px, py, angle)) {
            g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
            String msg = controller.isCheckedOutAtCashier()
                ? "Already Checked Out! Walk to the Green EXIT Door"
                : "[E] Cashier Counter — Ring Up & Bag Groceries";
            int bw = g2d.getFontMetrics().stringWidth(msg) + 36;
            g2d.setColor(new Color(46, 34, 31, 235));
            g2d.fillRoundRect(width / 2 - bw / 2, height - 76, bw, 40, 16, 16);
            g2d.setColor(new Color(247, 206, 82));
            g2d.drawString(msg, width / 2 - bw / 2 + 18, height - 50);
        } else if (store.isFacingExit(px, py, angle)) {
            g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
            String msg = "[E] Exit Store & Return to Scooter";
            int bw = g2d.getFontMetrics().stringWidth(msg) + 36;
            g2d.setColor(new Color(46, 34, 31, 235));
            g2d.fillRoundRect(width / 2 - bw / 2, height - 76, bw, 40, 16, 16);
            g2d.setColor(new Color(142, 214, 122));
            g2d.drawString(msg, width / 2 - bw / 2 + 18, height - 50);
        }
    }

    private BufferedImage getWallTexture(int cellType) {
        return switch (cellType) {
            case 2 -> SpriteManager.getSprite("shelf_produce");
            case 3 -> SpriteManager.getSprite("shelf_dairy");
            case 4 -> SpriteManager.getSprite("shelf_bakery");
            case 5 -> SpriteManager.getSprite("shelf_pet");
            case 6 -> SpriteManager.getSprite("shelf_cashier");
            case 9 -> SpriteManager.getSprite("wall_exit");
            default -> SpriteManager.getSprite("wall_plaster");
        };
    }

    private void renderShoppingList(Graphics2D g2d, int height, GameController controller) {
        GroceryOrder order = controller.getOrderManager().getActiveOrder();
        if (order == null) return;
        Inventory inv = controller.getPlayer().getInventory();

        int lw = 285;
        int lh = 205;
        int lx = 20;
        int ly = height - lh - 20;

        g2d.setColor(new Color(252, 245, 228, 242));
        g2d.fillRoundRect(lx, ly, lw, lh, 16, 16);
        g2d.setColor(new Color(46, 34, 31));
        g2d.setStroke(new BasicStroke(2.2f));
        g2d.drawRoundRect(lx, ly, lw, lh, 16, 16);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("Shopping List (" + order.getOrderId() + ")", lx + 16, ly + 28);

        int rowY = ly + 52;
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 13));
        for (GroceryItem req : order.getRequiredItems()) {
            boolean got = inv.containsItem(req);
            g2d.setColor(got ? new Color(56, 142, 60) : new Color(46, 34, 31));
            String check = got ? "[✓] " : "[  ] ";
            g2d.drawString(check + req.getName() + " (" + req.getCategory() + ")", lx + 16, rowY);
            rowY += 23;
        }

        // Cashier Checkout Step Line
        boolean allPicked = order.isShoppingComplete(inv);
        boolean checkedOut = controller.isCheckedOutAtCashier();
        g2d.setColor(checkedOut ? new Color(56, 142, 60) : (allPicked ? new Color(214, 66, 38) : new Color(110, 105, 100)));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString((checkedOut ? "[✓] " : "[  ] ") + "Pay at Cashier Counter", lx + 16, rowY + 4);

        if (allPicked && checkedOut) {
            g2d.setColor(new Color(56, 142, 60));
            g2d.drawString("Bagged! Walk to the EXIT door.", lx + 16, ly + lh - 14);
        } else if (allPicked) {
            g2d.setColor(new Color(214, 66, 38));
            g2d.drawString("Next: Walk to CHECKOUT counter!", lx + 16, ly + lh - 14);
        }
        g2d.setStroke(new BasicStroke(1f));
    }

    private void renderProductInspectionCard(Graphics2D g2d, int width, int height, ShelfProduct sp, GameController controller) {
        GroceryItem item = sp.getItem();
        boolean needed = controller.getOrderManager().getActiveOrder() != null
            && controller.getOrderManager().getActiveOrder().getRequiredItems().contains(item);

        int cw = 315;
        int ch = 124;
        int cx = width / 2 - cw / 2;
        int cy = height / 2 + 26;

        g2d.setColor(new Color(252, 245, 228, 246));
        g2d.fillRoundRect(cx, cy, cw, ch, 18, 18);
        g2d.setColor(new Color(46, 34, 31));
        g2d.setStroke(new BasicStroke(2.4f));
        g2d.drawRoundRect(cx, cy, cw, ch, 18, 18);

        BufferedImage icon = SpriteManager.getSprite(item.getId());
        g2d.drawImage(icon, cx + 18, cy + 26, 52, 52, null);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2d.drawString(item.getName(), cx + 82, cy + 38);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.drawString("Aisle: " + item.getCategory() + (needed ? "  ★ Needed!" : ""), cx + 82, cy + 58);

        g2d.setColor(new Color(56, 142, 60));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("[E] Collect Product", cx + 82, cy + 88);
        g2d.setStroke(new BasicStroke(1f));
    }
}