package com.barkexpress.entities;

import com.barkexpress.core.Game;

public interface Interactable {
    boolean canInteract(GameObject actor);

    String getInteractionPrompt();

    void onInteract(GameObject actor, Game game);
}