package com.barkexpress.gameplay;

import com.barkexpress.core.GameController;
import com.barkexpress.entities.PlayerCharacter;

public interface Interactable {
    boolean canInteract(PlayerCharacter player);
    String getInteractionPrompt();
    void interact(PlayerCharacter player, GameController controller);
}