package com.barkexpress.render;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.List;
import com.barkexpress.gps.RoadNode;
import com.barkexpress.world.TownWorld;

public class Software3DEngine {
    private BufferedImage frameBuffer;
    private int[] pixels;
    private int bufW = 0;
    private int bufH = 0;

    private double camX, camY, camZ;
    private double camHeading;
    private double focalLength;
    private int horizonY;

    public void beginFrame(int width, int height, double camX, double camY, double camZ, double camHeading) {
        if (frameBuffer == null || bufW != width || bufH != height) {
            bufW = width;
            bufH = height;
            frameBuffer = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            pixels = ((DataBufferInt) frameBuffer.getRaster().getDataBuffer()).getData();
        }
        this.camX = camX;
        this.camY = camY;
        this.camZ = camZ;
        this.camHeading = camHeading;
        this.horizonY = (int) (height * 0.36);
        this.focalLength = width * 0.62;
    }

    public BufferedImage getFrameBuffer() {
        return frameBuffer;
    }

    public int getHorizonY() {
        return horizonY;
    }

    /**
     * Per-scanline 3D perspective floor caster (PS1 / Mode-7 style) that renders
     * textured twilight ground, tiled sidewalks, asphalt roads, white borders, and yellow dashes.
     */
    public void renderSkyAndTerrain(TownWorld world, double timeSec) {
        double cos = Math.cos(camHeading);
        double sin = Math.sin(camHeading);
        double aspect = 1.15;
        List<RoadNode> nodes = world.getRoadGraph().getNodes();

        // 1. Twilight Purple-to-Sunset Sky Gradient (matching capybara reference aesthetic)
        for (int y = 0; y < horizonY; y++) {
            float t = (float) y / Math.max(1, horizonY);
            int r = (int) (54 + t * 176);
            int g = (int) (36 + t * 92);
            int b = (int) (98 + t * 44);
            int rgb = (r << 16) | (g << 8) | b;
            int rowStart = y * bufW;
            for (int x = 0; x < bufW; x++) {
                pixels[rowStart + x] = rgb;
            }
        }

        // 2. 3D Perspective Ground Plane Floor Casting (step by 2x2 blocks for fast 60 FPS in pure Java)
        for (int y = horizonY; y < bufH; y += 2) {
            double dyScreen = (y - horizonY) + 0.5;
            double forward = (camZ * focalLength) / dyScreen;
            double fog = Math.min(0.82, Math.max(0.0, (forward - 420.0) / 1450.0));

            int row0 = y * bufW;
            int row1 = (y + 1 < bufH) ? (y + 1) * bufW : row0;

            for (int x = 0; x < bufW; x += 2) {
                double right = ((x - bufW * 0.5) * forward) / (focalLength * aspect);
                double wx = camX + forward * cos - right * sin;
                double wy = camY + forward * sin + right * cos;

                int color = sampleGroundColor(wx, wy, nodes);
                if (fog > 0.01) {
                    color = blendFog(color, 0xB86A7A, fog);
                }

                pixels[row0 + x] = color;
                if (x + 1 < bufW) pixels[row0 + x + 1] = color;
                if (y + 1 < bufH) {
                    pixels[row1 + x] = color;
                    if (x + 1 < bufW) pixels[row1 + x + 1] = color;
                }
            }
        }
    }

    private int sampleGroundColor(double wx, double wy, List<RoadNode> nodes) {
        // Out-of-bounds coastal water / cliff border
        if (wx < 80 || wx > 1820 || wy < 80 || wy > 1820) {
            int wave = (((int) (wx * 0.08) ^ (int) (wy * 0.08)) & 15);
            return ((32 + wave) << 16) | ((64 + wave) << 8) | (108 + wave);
        }

        double minDistSq = 1e12;
        double alongPos = 0.0;

        for (int i = 0; i < nodes.size(); i++) {
            RoadNode a = nodes.get(i);
            List<RoadNode> neighbors = a.getNeighbors();
            for (int j = 0; j < neighbors.size(); j++) {
                RoadNode b = neighbors.get(j);
                double vx = b.getX() - a.getX();
                double vy = b.getY() - a.getY();
                double lenSq = vx * vx + vy * vy;
                double t = ((wx - a.getX()) * vx + (wy - a.getY()) * vy) / lenSq;
                if (t < 0.0) t = 0.0;
                else if (t > 1.0) t = 1.0;

                double px = a.getX() + t * vx;
                double py = a.getY() + t * vy;
                double dx = wx - px;
                double dy = wy - py;
                double dSq = dx * dx + dy * dy;
                if (dSq < minDistSq) {
                    minDistSq = dSq;
                    alongPos = t * Math.sqrt(lenSq);
                }
            }
        }

        // PS1-style pixel dither grain
        int grain = ((((int) (wx * 0.35)) * 73856093 ^ ((int) (wy * 0.35)) * 19349663) >> 24) & 15;

        // Road Asphalt (half-width = 66 units -> 66^2 = 4356)
        if (minDistSq < 4356.0) {
            // Dashed yellow centerline (within 3.2 units -> 10.2)
            if (minDistSq < 10.2 && ((int) (alongPos / 34.0) % 2 == 0)) {
                return 0xE8C23A;
            }
            // Crisp white shoulder lines (between 56 and 61 units -> 3136..3721)
            if (minDistSq > 3136.0 && minDistSq < 3721.0) {
                return 0xEAECEF;
            }
            int base = 44 + grain;
            return (base << 16) | ((base - 2) << 8) | (base + 3);
        }

        // Raised Tiled Tan Sidewalk (half-width = 96 units -> 96^2 = 9216)
        if (minDistSq < 9216.0) {
            boolean tile = (((int) (wx / 24.0) + (int) (wy / 24.0)) & 1) == 0;
            int r = (tile ? 182 : 166) + (grain >> 1);
            int g = (tile ? 154 : 138) + (grain >> 1);
            int b = (tile ? 124 : 110) + (grain >> 1);
            return (r << 16) | (g << 8) | b;
        }

        // Textured Earth & Grass Terrain
        int r = 104 + grain;
        int g = 88 + (grain >> 1);
        int b = 52 + (grain >> 2);
        return (r << 16) | (g << 8) | b;
    }

    private int blendFog(int c1, int c2, double t) {
        int r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        return (r << 16) | (g << 8) | b;
    }

    public double getDepth(double wx, double wy) {
        double dx = wx - camX;
        double dy = wy - camY;
        return dx * Math.cos(camHeading) + dy * Math.sin(camHeading);
    }

    public Point projectPoint(double wx, double wy, double wz) {
        double dx = wx - camX;
        double dy = wy - camY;
        double cos = Math.cos(camHeading);
        double sin = Math.sin(camHeading);

        double forward = dx * cos + dy * sin;
        double right = -dx * sin + dy * cos;

        if (forward < 16.0 || forward > 1800.0) return null;

        double scale = focalLength / forward;
        int sx = (int) (bufW * 0.5 + right * scale * 1.15);
        int sy = (int) (horizonY + (camZ - wz) * scale);
        return new Point(sx, sy);
    }

    /**
     * Renders a true 3D perspective extruded building/box with shaded walls, roof, and optional sign.
     */
    public void draw3DBox(Graphics2D g2d, double cx, double cy, double halfW, double halfD, double height,
                          Color wallColor, Color roofColor, String signText, Color signBg) {
        double depth = getDepth(cx, cy);
        if (depth < 24.0 || depth > 1700.0) return;

        // 4 bottom corners & 4 top corners in world space
        double[] xCorners = {cx - halfW, cx + halfW, cx + halfW, cx - halfW};
        double[] yCorners = {cy - halfD, cy - halfD, cy + halfD, cy + halfD};

        Point[] bot = new Point[4];
        Point[] top = new Point[4];
        for (int i = 0; i < 4; i++) {
            bot[i] = projectPoint(xCorners[i], yCorners[i], 0);
            top[i] = projectPoint(xCorners[i], yCorners[i], height);
            if (bot[i] == null || top[i] == null) return;
        }

        // Draw visible vertical faces (back-face culled relative to camera position)
        int[][] edges = {{0, 1}, {1, 2}, {2, 3}, {3, 0}};
        double[][] normals = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
        double[] shade = {1.0, 0.82, 0.72, 0.90};

        for (int f = 0; f < 4; f++) {
            int i1 = edges[f][0];
            int i2 = edges[f][1];
            double midX = (xCorners[i1] + xCorners[i2]) * 0.5;
            double midY = (yCorners[i1] + yCorners[i2]) * 0.5;
            double toCamX = camX - midX;
            double toCamY = camY - midY;

            // Only draw faces pointing toward the camera
            if (toCamX * normals[f][0] + toCamY * normals[f][1] > 0) {
                Color faceCol = scaleColor(wallColor, shade[f]);
                g2d.setColor(faceCol);
                int[] px = {bot[i1].x, bot[i2].x, top[i2].x, top[i1].x};
                int[] py = {bot[i1].y, bot[i2].y, top[i2].y, top[i1].y};
                g2d.fillPolygon(px, py, 4);

                g2d.setColor(new Color(28, 24, 26));
                g2d.drawPolygon(px, py, 4);

                // Draw glowing windows across the wall
                if (height >= 90 && depth < 1100) {
                    drawWallWindows(g2d, bot[i1], bot[i2], top[i1], top[i2]);
                }
            }
        }

        // Draw Roof if camera is above or near roof height
        if (camZ > height * 0.55) {
            g2d.setColor(roofColor);
            int[] rx = {top[0].x, top[1].x, top[2].x, top[3].x};
            int[] ry = {top[0].y, top[1].y, top[2].y, top[3].y};
            g2d.fillPolygon(rx, ry, 4);
            g2d.setColor(new Color(28, 24, 26));
            g2d.drawPolygon(rx, ry, 4);
        }

        // Overhead 3D Storefront / House Sign
        if (signText != null && depth < 1200) {
            Point signPt = projectPoint(cx, cy, height + 18);
            if (signPt != null) {
                double s = Math.max(0.45, Math.min(1.25, 340.0 / depth));
                int fontSize = Math.max(10, (int) (15 * s));
                g2d.setFont(new Font("SansSerif", Font.BOLD, fontSize));
                FontMetrics fm = g2d.getFontMetrics();
                int sw = fm.stringWidth(signText) + 18;
                int sh = fontSize + 10;
                g2d.setColor(signBg);
                g2d.fillRoundRect(signPt.x - sw / 2, signPt.y - sh / 2, sw, sh, 8, 8);
                g2d.setColor(Color.WHITE);
                g2d.drawRoundRect(signPt.x - sw / 2, signPt.y - sh / 2, sw, sh, 8, 8);
                g2d.drawString(signText, signPt.x - fm.stringWidth(signText) / 2, signPt.y + fm.getAscent() / 2 - 2);
            }
        }
    }

    private void drawWallWindows(Graphics2D g2d, Point b1, Point b2, Point t1, Point t2) {
        g2d.setColor(new Color(255, 224, 130, 195));
        for (int row = 1; row <= 2; row++) {
            double v = row * 0.32;
            for (int col = 1; col <= 2; col++) {
                double u = col * 0.33;
                int x1 = (int) (lerp(b1.x, b2.x, u - 0.08) * (1 - v) + lerp(t1.x, t2.x, u - 0.08) * v);
                int y1 = (int) (lerp(b1.y, b2.y, u - 0.08) * (1 - v) + lerp(t1.y, t2.y, u - 0.08) * v);
                int x2 = (int) (lerp(b1.x, b2.x, u + 0.08) * (1 - v) + lerp(t1.x, t2.x, u + 0.08) * v);
                int y2 = (int) (lerp(b1.y, b2.y, u + 0.08) * (1 - v) + lerp(t1.y, t2.y, u + 0.08) * v);
                int h = Math.max(4, Math.abs(t1.y - b1.y) / 7);
                g2d.fillRect(Math.min(x1, x2), Math.min(y1, y2) - h, Math.max(3, Math.abs(x2 - x1)), h);
            }
        }
    }

    private double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private Color scaleColor(Color c, double f) {
        return new Color(
            Math.max(0, Math.min(255, (int) (c.getRed() * f))),
            Math.max(0, Math.min(255, (int) (c.getGreen() * f))),
            Math.max(0, Math.min(255, (int) (c.getBlue() * f)))
        );
    }
}