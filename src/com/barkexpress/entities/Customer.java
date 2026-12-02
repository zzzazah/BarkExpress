package com.barkexpress.entities;

import java.awt.*;
import java.awt.image.BufferedImage;
import com.barkexpress.assets.SpriteManager;
import com.barkexpress.render.CameraProjection;
import com.barkexpress.render.Software3DEngine;

public class Customer extends Character {
    private final String address;
    private final String greeting;

    public Customer(String name, String address, String greeting, double x, double y) {
        super(name, x, y, 22, 22, 0.0);
        this.address = address;
        this.greeting = greeting;
    }

    public String getAddress() { return address; }
    public String getGreeting() { return greeting; }

    @Override
    public void update(double dt) { }

    @Override
    public void render(Graphics2D g2d, CameraProjection projection) { }

    public void render3D(Graphics2D g2d, Software3DEngine engine) {
        double wx = getX();
        double wy = getY();
        double depth = engine.getDepth(wx, wy);
        if (depth < 20.0 || depth > 1400.0) return;
        Point base = engine.projectPoint(wx, wy, 0);
        Point top = engine.projectPoint(wx, wy, 52);
        if (base == null || top == null) return;

        int h = Math.max(16, base.y - top.y);
        int w = (int) (h * 0.7);
        BufferedImage sprite = SpriteManager.getSprite("customer");
        g2d.drawImage(sprite, base.x - w / 2, top.y, w, h, null);
    }
}