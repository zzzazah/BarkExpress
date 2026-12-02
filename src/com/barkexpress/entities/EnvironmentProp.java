package com.barkexpress.entities;

import java.awt.*;
import com.barkexpress.render.CameraProjection;
import com.barkexpress.render.Software3DEngine;

public class EnvironmentProp extends GameObject {
    private final String propType;

    public EnvironmentProp(String propType, double x, double y, boolean solid) {
        super(x, y, 26, 26, solid);
        this.propType = propType;
    }

    public String getPropType() { return propType; }

    @Override
    public void update(double dt) { }

    @Override
    public void render(Graphics2D g2d, CameraProjection projection) { }

    public void render3D(Graphics2D g2d, Software3DEngine engine) {
        double wx = getX();
        double wy = getY();
        double depth = engine.getDepth(wx, wy);
        if (depth < 20.0 || depth > 1650.0) return;

        Point base = engine.projectPoint(wx, wy, 0);
        if (base == null) return;

        if ("tree".equals(propType)) {
            Point trunkTop = engine.projectPoint(wx, wy, 58);
            Point crownTop = engine.projectPoint(wx, wy, 138);
            if (trunkTop == null || crownTop == null) return;

            int h = Math.max(16, base.y - crownTop.y);
            int trunkW = Math.max(4, h / 9);
            int canopyW = Math.max(18, (int) (h * 0.72));

            g2d.setColor(new Color(20, 18, 22, 95));
            g2d.fillOval(base.x - canopyW / 2, base.y - canopyW / 6, canopyW, canopyW / 3);

            g2d.setColor(new Color(98, 64, 42));
            g2d.fillRect(base.x - trunkW / 2, trunkTop.y, trunkW, base.y - trunkTop.y);

            g2d.setColor(new Color(44, 96, 48));
            g2d.fillOval(base.x - canopyW / 2, crownTop.y + h / 5, canopyW, (int) (h * 0.55));
            g2d.setColor(new Color(72, 138, 66));
            g2d.fillOval(base.x - (int) (canopyW * 0.42), crownTop.y, (int) (canopyW * 0.84), (int) (h * 0.50));
            g2d.setColor(new Color(108, 174, 88));
            g2d.fillOval(base.x - canopyW / 4, crownTop.y + 4, canopyW / 2, h / 4);
        } else if ("streetlight".equals(propType)) {
            Point top = engine.projectPoint(wx, wy, 128);
            if (top == null) return;
            int poleH = Math.max(14, base.y - top.y);
            int poleW = Math.max(3, poleH / 26);

            int poolR = Math.max(10, poleH / 3);
            g2d.setColor(new Color(255, 224, 128, 55));
            g2d.fillOval(base.x - poolR, base.y - poolR / 3, poolR * 2, (int) (poolR * 0.66));

            g2d.setColor(new Color(72, 78, 88));
            g2d.fillRect(base.x - poleW / 2, top.y, poleW, poleH);
            g2d.fillRect(base.x, top.y, poleW * 3, Math.max(2, poleW));

            int bulb = Math.max(6, poleH / 14);
            g2d.setColor(new Color(255, 240, 165));
            g2d.fillOval(base.x + poleW * 2 - bulb / 2, top.y - bulb / 3, bulb, bulb);
        } else {
            engine.draw3DBox(g2d, wx, wy, 22, 10, 18, new Color(156, 104, 62), new Color(182, 124, 76), null, null);
        }
    }
}