package com.barkexpress.assets;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class SpriteManager {
    private static final Map<String, BufferedImage> cache = new HashMap<>();
    public static final Color INK = new Color(46, 34, 31);
    private static Color activeHelmetColor = new Color(77, 166, 255);

    public static void setActiveHelmetColor(Color color) {
        if (color != null && !color.equals(activeHelmetColor)) {
            activeHelmetColor = color;
            cache.keySet().removeIf(k -> k.startsWith("bulldog_"));
        }
    }

    public static Color getActiveHelmetColor() {
        return activeHelmetColor;
    }

    public static BufferedImage getSprite(String key) {
        return cache.computeIfAbsent(key, SpriteManager::buildSprite);
    }

    private static BufferedImage buildSprite(String key) {
        if (key.startsWith("bulldog_side_")) {
            int frame = key.endsWith("2") ? 1 : 0;
            return createSideScooterBulldog(frame);
        }
        if (key.startsWith("bulldog_")) {
            int tilt = key.contains("left") ? -1 : (key.contains("right") ? 1 : 0);
            int frame = key.endsWith("2") ? 1 : 0;
            return createRearBulldogScooter(tilt, frame);
        }
        return switch (key) {
            case "tree" -> createCozyTree();
            case "streetlight" -> createCozyLamp();
            case "bench" -> createCozyBench();
            case "sign" -> createCozyFencePost();
            case "customer" -> createCozyCustomer();
            case "shelf_produce" -> createShelfTexture(new Color(142, 189, 104), new Color(224, 82, 72), new Color(247, 198, 72));
            case "shelf_dairy" -> createShelfTexture(new Color(132, 184, 219), Color.WHITE, new Color(247, 214, 102));
            case "shelf_bakery" -> createShelfTexture(new Color(196, 138, 84), new Color(224, 158, 78), new Color(181, 108, 56));
            case "shelf_pet" -> createShelfTexture(new Color(219, 128, 104), new Color(252, 244, 224), new Color(118, 179, 157));
            case "shelf_cashier" -> createCashierTexture();
            case "wall_plaster" -> createPlasterWallTexture();
            case "wall_exit" -> createExitDoorTexture();
            default -> createItemIcon(key);
        };
    }

    private static BufferedImage createSideScooterBulldog(int frame) {
        BufferedImage img = new BufferedImage(120, 96, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int bob = frame * 2;
        Color furTan = new Color(214, 152, 96);
        Color furCream = new Color(248, 232, 208);
        Color furShade = new Color(173, 112, 62);
        Color scooterCoral = new Color(219, 88, 68);
        Color scooterCream = new Color(252, 245, 228);
        Color helmetCol = activeHelmetColor;

        g.setColor(new Color(46, 34, 31, 65));
        g.fillOval(14, 82, 92, 10);

        drawWheel(g, 30, 74, 14, frame);
        drawWheel(g, 88, 74, 14, frame);

        g.setStroke(new BasicStroke(2.5f));
        g.setColor(scooterCoral);
        g.fillRoundRect(20, 56 + bob, 34, 18, 14, 14);
        g.fillRoundRect(46, 64 + bob, 32, 10, 8, 8);
        g.fillRoundRect(74, 42 + bob, 16, 32, 12, 12);
        g.setColor(INK);
        g.drawRoundRect(20, 56 + bob, 34, 18, 14, 14);
        g.drawRoundRect(74, 42 + bob, 16, 32, 12, 12);

        g.setColor(new Color(255, 238, 156));
        g.fillOval(87, 36 + bob, 9, 9);
        g.setColor(INK);
        g.drawOval(87, 36 + bob, 9, 9);
        g.drawLine(76, 42 + bob, 68, 36 + bob);

        g.setColor(scooterCream);
        g.fillRoundRect(8, 34 + bob, 26, 22, 6, 6);
        g.setColor(scooterCoral);
        g.fillRect(9, 41 + bob, 24, 4);
        g.setColor(INK);
        g.drawRoundRect(8, 34 + bob, 26, 22, 6, 6);
        g.setFont(new Font("SansSerif", Font.BOLD, 6));
        g.drawString("BARK", 12, 40 + bob);
        g.drawString("EXPR", 12, 52 + bob);

        // Bulldog Torso (Natural fur ONLY — no uniform)
        g.setColor(furTan);
        g.fillRoundRect(38, 34 + bob, 24, 22, 12, 12);
        g.setColor(furCream);
        g.fillOval(49, 38 + bob, 12, 14);
        g.setColor(INK);
        g.drawRoundRect(38, 34 + bob, 24, 22, 12, 12);

        g.setColor(furTan);
        g.fillRoundRect(54, 37 + bob, 18, 8, 6, 6);
        g.setColor(INK);
        g.drawRoundRect(54, 37 + bob, 18, 8, 6, 6);

        g.setColor(furTan);
        g.fillRoundRect(42, 14 + bob, 26, 22, 12, 12);
        g.setColor(furCream);
        g.fillRoundRect(56, 23 + bob, 14, 12, 8, 8);
        g.setColor(INK);
        g.drawRoundRect(42, 14 + bob, 26, 22, 12, 12);
        g.fillOval(66, 23 + bob, 4, 4);
        g.fillOval(57, 20 + bob, 3, 3);
        g.setColor(furShade);
        g.fillOval(43, 21 + bob, 7, 10);
        g.setColor(INK);
        g.drawOval(43, 21 + bob, 7, 10);

        g.setColor(helmetCol);
        g.fillArc(40, 9 + bob, 28, 20, 0, 180);
        g.setColor(INK);
        g.drawArc(40, 9 + bob, 28, 20, 0, 180);
        g.drawLine(40, 19 + bob, 68, 19 + bob);
        g.drawLine(50, 19 + bob, 52, 33 + bob);

        g.dispose();
        return img;
    }

    private static void drawWheel(Graphics2D g, int cx, int cy, int r, int frame) {
        g.setColor(new Color(48, 46, 52));
        g.fillOval(cx - r, cy - r, r * 2, r * 2);
        g.setColor(new Color(235, 230, 220));
        g.fillOval(cx - r / 2, cy - r / 2, r, r);
        g.setColor(INK);
        g.drawOval(cx - r, cy - r, r * 2, r * 2);
        if (frame == 0) g.drawLine(cx - r / 2, cy, cx + r / 2, cy);
        else g.drawLine(cx, cy - r / 2, cx, cy + r / 2);
    }

    private static BufferedImage createRearBulldogScooter(int tilt, int frame) {
        BufferedImage img = new BufferedImage(96, 112, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(2.4f));

        Color furTan = new Color(214, 152, 96);
        Color furShade = new Color(173, 112, 62);
        Color furCream = new Color(248, 232, 208);
        Color helmetCol = activeHelmetColor;
        Color helmetLight = helmetCol.brighter();
        Color scooterCoral = new Color(219, 88, 68);
        Color scooterDark = new Color(176, 62, 46);
        Color topboxCream = new Color(252, 245, 228);

        int lean = tilt * 5;
        int bob = frame * 2;

        g.setColor(new Color(46, 34, 31, 75));
        g.fillOval(18, 96, 60, 12);

        g.setColor(new Color(44, 42, 48));
        g.fillRoundRect(41 + lean / 2, 78, 14, 24, 8, 8);
        g.setColor(frame == 0 ? new Color(110, 115, 125) : new Color(75, 80, 90));
        g.fillRect(46 + lean / 2, 82, 4, 16);
        g.setColor(INK);
        g.drawRoundRect(41 + lean / 2, 78, 14, 24, 8, 8);

        g.setColor(scooterCoral);
        g.fillRoundRect(24 + lean / 2, 64 + bob, 48, 22, 14, 14);
        g.setColor(scooterDark);
        g.fillRoundRect(26 + lean / 2, 78 + bob, 44, 7, 6, 6);
        g.setColor(INK);
        g.drawRoundRect(24 + lean / 2, 64 + bob, 48, 22, 14, 14);

        g.setColor(new Color(255, 92, 72));
        g.fillRoundRect(42 + lean / 2, 73 + bob, 12, 6, 4, 4);
        g.setColor(INK);
        g.drawRoundRect(42 + lean / 2, 73 + bob, 12, 6, 4, 4);

        g.setColor(new Color(228, 232, 238));
        g.fillRoundRect(16 + lean, 38 + bob, 64, 5, 4, 4);
        g.fillOval(13 + lean, 31 + bob, 8, 7);
        g.fillOval(75 + lean, 31 + bob, 8, 7);
        g.setColor(INK);
        g.drawOval(13 + lean, 31 + bob, 8, 7);
        g.drawOval(75 + lean, 31 + bob, 8, 7);

        // Bulldog Torso (Pure tan fur — strictly NO uniform!)
        g.setColor(furTan);
        g.fillRoundRect(27 + lean, 30 + bob, 42, 26, 16, 16);
        g.setColor(furShade);
        g.fillRoundRect(30 + lean, 45 + bob, 36, 9, 8, 8);
        g.setColor(INK);
        g.drawRoundRect(27 + lean, 30 + bob, 42, 26, 16, 16);

        g.setColor(furCream);
        g.fillOval(20 + lean, 36 + bob, 10, 9);
        g.fillOval(66 + lean, 36 + bob, 10, 9);
        g.setColor(INK);
        g.drawOval(20 + lean, 36 + bob, 10, 9);
        g.drawOval(66 + lean, 36 + bob, 10, 9);

        g.setColor(furTan);
        g.fillRoundRect(26 + lean, 10 + bob, 44, 26, 16, 16);
        g.setColor(furCream);
        g.fillOval(25 + lean, 23 + bob, 11, 10);
        g.fillOval(60 + lean, 23 + bob, 11, 10);
        g.setColor(furShade);
        g.fillOval(22 + lean, 18 + bob, 7, 12);
        g.fillOval(67 + lean, 18 + bob, 7, 12);
        g.setColor(INK);
        g.drawRoundRect(26 + lean, 10 + bob, 44, 26, 16, 16);

        g.setColor(helmetCol);
        g.fillArc(25 + lean, 3 + bob, 46, 24, 0, 180);
        g.setColor(helmetLight);
        g.fillOval(32 + lean, 6 + bob, 14, 5);
        g.setColor(Color.WHITE);
        g.fillRect(46 + lean, 4 + bob, 4, 11);
        g.setColor(INK);
        g.drawArc(25 + lean, 3 + bob, 46, 24, 0, 180);
        g.drawLine(25 + lean, 15 + bob, 71 + lean, 15 + bob);

        g.setColor(topboxCream);
        g.fillRoundRect(25 + lean / 2, 44 + bob, 46, 26, 8, 8);
        g.setColor(scooterCoral);
        g.fillRect(26 + lean / 2, 46 + bob, 44, 5);
        g.setColor(INK);
        g.drawRoundRect(25 + lean / 2, 44 + bob, 46, 26, 8, 8);
        g.setFont(new Font("SansSerif", Font.BOLD, 8));
        g.drawString("BARK", 36 + lean / 2, 59 + bob);
        g.drawString("EXPRESS", 29 + lean / 2, 67 + bob);

        g.dispose();
        return img;
    }

    private static BufferedImage createCozyTree() {
        BufferedImage img = new BufferedImage(72, 92, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(2.2f));
        g.setColor(new Color(46, 34, 31, 65));
        g.fillOval(14, 78, 44, 10);
        g.setColor(new Color(138, 92, 58));
        g.fillRoundRect(30, 50, 12, 32, 6, 6);
        g.setColor(INK);
        g.drawRoundRect(30, 50, 12, 32, 6, 6);
        g.setColor(new Color(74, 138, 76));
        g.fillOval(10, 22, 52, 38);
        g.setColor(new Color(116, 179, 94));
        g.fillOval(14, 10, 44, 36);
        g.setColor(new Color(164, 212, 122));
        g.fillOval(22, 14, 24, 16);
        g.setColor(INK);
        g.drawOval(10, 22, 52, 38);
        g.drawOval(14, 10, 44, 36);
        g.dispose();
        return img;
    }

    private static BufferedImage createCozyLamp() {
        BufferedImage img = new BufferedImage(28, 74, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(46, 34, 31, 60));
        g.fillOval(7, 66, 14, 6);
        g.setColor(new Color(72, 78, 88));
        g.fillRect(12, 18, 4, 50);
        g.setColor(new Color(255, 236, 153));
        g.fillOval(7, 6, 14, 14);
        g.setColor(INK);
        g.drawOval(7, 6, 14, 14);
        g.dispose();
        return img;
    }

    private static BufferedImage createCozyBench() {
        BufferedImage img = new BufferedImage(48, 30, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(46, 34, 31, 60));
        g.fillOval(4, 22, 40, 6);
        g.setColor(new Color(196, 134, 78));
        g.fillRoundRect(6, 10, 36, 6, 3, 3);
        g.fillRoundRect(6, 17, 36, 5, 3, 3);
        g.setColor(INK);
        g.drawRoundRect(6, 10, 36, 6, 3, 3);
        g.drawRoundRect(6, 17, 36, 5, 3, 3);
        g.dispose();
        return img;
    }

    private static BufferedImage createCozyFencePost() {
        BufferedImage img = new BufferedImage(26, 36, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(168, 118, 72));
        g.fillRoundRect(8, 8, 10, 26, 4, 4);
        g.setColor(INK);
        g.drawRoundRect(8, 8, 10, 26, 4, 4);
        g.dispose();
        return img;
    }

    private static BufferedImage createCozyCustomer() {
        BufferedImage img = new BufferedImage(36, 52, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(2f));
        g.setColor(new Color(46, 34, 31, 65));
        g.fillOval(8, 44, 20, 6);
        g.setColor(new Color(92, 128, 184));
        g.fillRoundRect(12, 30, 12, 16, 6, 6);
        g.setColor(new Color(235, 134, 84));
        g.fillRoundRect(9, 18, 18, 15, 8, 8);
        g.setColor(new Color(252, 214, 182));
        g.fillOval(11, 5, 14, 14);
        g.setColor(new Color(102, 68, 52));
        g.fillArc(10, 4, 16, 10, 0, 180);
        g.setColor(INK);
        g.drawRoundRect(9, 18, 18, 15, 8, 8);
        g.drawOval(11, 5, 14, 14);
        g.dispose();
        return img;
    }

    private static BufferedImage createShelfTexture(Color frameColor, Color itemA, Color itemB) {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(242, 234, 218));
        g.fillRect(0, 0, 64, 64);
        g.setColor(frameColor);
        g.fillRect(0, 0, 64, 6);
        g.fillRect(0, 0, 4, 64);
        g.fillRect(60, 0, 4, 64);

        for (int row = 0; row < 3; row++) {
            int y = 18 + row * 16;
            g.setColor(new Color(138, 92, 58));
            g.fillRect(4, y, 56, 3);
            g.setColor(INK);
            g.drawLine(4, y, 60, y);
            for (int col = 0; col < 4; col++) {
                int ix = 8 + col * 13;
                g.setColor((col + row) % 2 == 0 ? itemA : itemB);
                g.fillRoundRect(ix, y - 10, 9, 10, 3, 3);
                g.setColor(INK);
                g.drawRoundRect(ix, y - 10, 9, 10, 3, 3);
            }
        }
        g.dispose();
        return img;
    }

    private static BufferedImage createCashierTexture() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(245, 237, 220));
        g.fillRect(0, 0, 64, 64);
        // Wooden checkout counter base
        g.setColor(new Color(156, 102, 62));
        g.fillRect(0, 32, 64, 32);
        g.setColor(INK);
        g.drawRect(0, 32, 63, 31);
        // Cash register terminal
        g.setColor(new Color(54, 62, 74));
        g.fillRoundRect(20, 18, 24, 14, 4, 4);
        g.setColor(new Color(88, 214, 141));
        g.fillRect(24, 21, 16, 6);
        // Overhead "CHECKOUT" sign
        g.setColor(new Color(219, 88, 68));
        g.fillRoundRect(10, 3, 44, 10, 4, 4);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 6));
        g.drawString("CHECKOUT", 14, 10);
        g.dispose();
        return img;
    }

    private static BufferedImage createPlasterWallTexture() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(245, 237, 220));
        g.fillRect(0, 0, 64, 64);
        g.setColor(new Color(132, 184, 168));
        g.fillRect(0, 44, 64, 20);
        g.setColor(new Color(196, 138, 84));
        g.fillRect(0, 42, 64, 3);
        g.dispose();
        return img;
    }

    private static BufferedImage createExitDoorTexture() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(235, 228, 214));
        g.fillRect(0, 0, 64, 64);
        g.setColor(new Color(168, 222, 240));
        g.fillRect(10, 14, 44, 50);
        g.setColor(INK);
        g.drawRect(10, 14, 44, 50);
        g.drawLine(32, 14, 32, 64);
        g.setColor(new Color(67, 179, 114));
        g.fillRoundRect(16, 3, 32, 9, 3, 3);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 7));
        g.drawString("EXIT", 23, 10);
        g.dispose();
        return img;
    }

    private static BufferedImage createItemIcon(String key) {
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(2f));

        if (key.contains("milk")) {
            g.setColor(Color.WHITE);
            g.fillRoundRect(8, 6, 16, 20, 4, 4);
            g.setColor(new Color(102, 176, 214));
            g.fillRect(8, 12, 16, 6);
            g.setColor(INK);
            g.drawRoundRect(8, 6, 16, 20, 4, 4);
        } else if (key.contains("apple")) {
            g.setColor(new Color(224, 78, 68));
            g.fillOval(6, 9, 20, 18);
            g.setColor(new Color(116, 179, 94));
            g.fillOval(16, 4, 8, 5);
            g.setColor(INK);
            g.drawOval(6, 9, 20, 18);
        } else if (key.contains("bread")) {
            g.setColor(new Color(219, 152, 74));
            g.fillRoundRect(5, 10, 22, 14, 8, 8);
            g.setColor(INK);
            g.drawRoundRect(5, 10, 22, 14, 8, 8);
        } else if (key.contains("cheese")) {
            g.setColor(new Color(247, 206, 82));
            g.fillPolygon(new int[]{5, 27, 27}, new int[]{22, 9, 24}, 3);
            g.setColor(INK);
            g.drawPolygon(new int[]{5, 27, 27}, new int[]{22, 9, 24}, 3);
        } else if (key.contains("treats")) {
            g.setColor(new Color(224, 114, 84));
            g.fillRoundRect(7, 6, 18, 20, 4, 4);
            g.setColor(new Color(252, 245, 228));
            g.fillRect(10, 13, 12, 5);
            g.setColor(INK);
            g.drawRoundRect(7, 6, 18, 20, 4, 4);
        } else {
            g.setColor(new Color(247, 168, 56));
            g.fillRoundRect(9, 7, 14, 19, 5, 5);
            g.setColor(INK);
            g.drawRoundRect(9, 7, 14, 19, 5, 5);
        }
        g.dispose();
        return img;
    }
}