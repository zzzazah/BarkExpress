package com.barkexpress.entities;

import java.awt.Graphics2D;
import com.barkexpress.gameplay.Inventory;
import com.barkexpress.render.CameraProjection;

public class PlayerCharacter extends Character {
    private int coins;
    private int completedDeliveries;
    private final boolean hasHelmet = true;
    private boolean ridingScooter;
    private final Scooter scooter;
    private final Inventory inventory;

    public PlayerCharacter(String name, double x, double y) {
        super(name, x, y, 28, 34, 4.2);
        this.coins = 0;
        this.completedDeliveries = 0;
        this.ridingScooter = true;
        this.scooter = new Scooter(x, y);
        this.inventory = new Inventory();
        setFacingAngle(scooter.getHeading());
    }

    public int getCoins() { return coins; }

    public void addCoins(int amount) {
        if (amount > 0) {
            this.coins += amount;
        }
    }

    public int getCompletedDeliveries() { return completedDeliveries; }
    public void incrementDeliveries() { this.completedDeliveries++; }
    public boolean hasHelmet() { return hasHelmet; }
    public boolean isRidingScooter() { return ridingScooter; }
    public void setRidingScooter(boolean ridingScooter) { this.ridingScooter = ridingScooter; }
    public Scooter getScooter() { return scooter; }
    public Inventory getInventory() { return inventory; }

    @Override
    public void update(double dt) {
        if (ridingScooter) {
            scooter.update(dt);
            setX(scooter.getX());
            setY(scooter.getY());
            setFacingAngle(scooter.getHeading());
        }
    }

    @Override
    public void render(Graphics2D g2d, CameraProjection projection) {
        if (ridingScooter) {
            scooter.render(g2d, projection);
        }
    }
}