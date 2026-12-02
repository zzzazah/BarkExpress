package com.barkexpress.world;

import java.awt.*;
import com.barkexpress.core.GameController;
import com.barkexpress.entities.GameObject;
import com.barkexpress.entities.PlayerCharacter;
import com.barkexpress.gameplay.Interactable;
import com.barkexpress.render.CameraProjection;
import com.barkexpress.render.Software3DEngine;

public class GroceryMarket extends GameObject implements Interactable {
    private final String buildingName;
    private final String address;
    private final double doorX;
    private final double doorY;
    private final Color roofColor;
    private final StoreLayout storeLayout;

    public GroceryMarket(String buildingName, String address, double x, double y, double doorX, double doorY, Color roofColor) {
        super(x, y, 130, 110, true);
        this.buildingName = buildingName;
        this.address = address;
        this.doorX = doorX;
        this.doorY = doorY;
        this.roofColor = roofColor;
        this.storeLayout = new StoreLayout();
    }

    public String getBuildingName() { return buildingName; }
    public String getAddress() { return address; }
    public double getDoorX() { return doorX; }
    public double getDoorY() { return doorY; }
    public StoreLayout getStoreLayout() { return storeLayout; }

    @Override
    public void update(double dt) { }

    @Override
    public void render(Graphics2D g2d, CameraProjection projection) { }

    public void render3D(Graphics2D g2d, Software3DEngine engine) {
        engine.draw3DBox(
            g2d, getX(), getY(), 66, 56, 135,
            new Color(236, 228, 214),
            roofColor,
            buildingName.toUpperCase(),
            roofColor
        );
    }

    @Override
    public boolean canInteract(PlayerCharacter player) {
        double dist = Math.hypot(player.getX() - doorX, player.getY() - doorY);
        return dist <= 88.0;
    }

    @Override
    public String getInteractionPrompt() {
        return "Press [E] to enter " + buildingName;
    }

    @Override
    public void interact(PlayerCharacter player, GameController controller) {
        controller.enterStore(this);
    }
}