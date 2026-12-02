package com.barkexpress.world;

import java.awt.*;
import com.barkexpress.core.GameController;
import com.barkexpress.entities.Customer;
import com.barkexpress.entities.GameObject;
import com.barkexpress.entities.PlayerCharacter;
import com.barkexpress.gameplay.Interactable;
import com.barkexpress.render.CameraProjection;
import com.barkexpress.render.Software3DEngine;

public class CustomerHouse extends GameObject implements Interactable {
    private final String address;
    private final double doorX;
    private final double doorY;
    private final Color roofColor;
    private final Customer resident;

    public CustomerHouse(String address, double x, double y, double doorX, double doorY, Color roofColor, Customer resident) {
        super(x, y, 108, 96, true);
        this.address = address;
        this.doorX = doorX;
        this.doorY = doorY;
        this.roofColor = roofColor;
        this.resident = resident;
    }

    public String getAddress() { return address; }
    public double getDoorX() { return doorX; }
    public double getDoorY() { return doorY; }
    public Customer getResident() { return resident; }

    @Override
    public void update(double dt) { }

    @Override
    public void render(Graphics2D g2d, CameraProjection projection) { }

    public void render3D(Graphics2D g2d, Software3DEngine engine) {
        engine.draw3DBox(
            g2d, getX(), getY(), 54, 48, 105,
            new Color(224, 212, 194),
            roofColor,
            address,
            new Color(38, 44, 54, 220)
        );
    }

    @Override
    public boolean canInteract(PlayerCharacter player) {
        double dist = Math.hypot(player.getX() - doorX, player.getY() - doorY);
        return dist <= 88.0;
    }

    @Override
    public String getInteractionPrompt() {
        return "Press [E] to deliver to " + address;
    }

    @Override
    public void interact(PlayerCharacter player, GameController controller) {
        controller.attemptDelivery(this);
    }
}