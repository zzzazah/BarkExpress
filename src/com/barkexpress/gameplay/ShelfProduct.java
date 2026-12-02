package com.barkexpress.gameplay;

import com.barkexpress.assets.SoundEffects;
import com.barkexpress.core.GameController;
import com.barkexpress.entities.PlayerCharacter;

public class ShelfProduct implements Interactable {
    private final GroceryItem item;
    private final int gridX;
    private final int gridY;
    private boolean collected;

    public ShelfProduct(GroceryItem item, int gridX, int gridY) {
        this.item = item;
        this.gridX = gridX;
        this.gridY = gridY;
        this.collected = false;
    }

    public GroceryItem getItem() { return item; }
    public int getGridX() { return gridX; }
    public int getGridY() { return gridY; }
    public boolean isCollected() { return collected; }

    @Override
    public boolean canInteract(PlayerCharacter player) {
        return !collected;
    }

    @Override
    public String getInteractionPrompt() {
        return "[E] Inspect " + item.getName();
    }

    @Override
    public void interact(PlayerCharacter player, GameController controller) {
        if (!collected) {
            collected = true;
            player.getInventory().addItem(item);
            SoundEffects.playPickup();
        }
    }
}