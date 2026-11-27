package com.barkexpress.core;

public class ScreenManager {
    private GameState currentState;
    private GameState previousState;

    public ScreenManager(GameState initialState) {
        this.currentState = initialState;
        this.previousState = initialState;
    }

    public void setState(GameState newState) {
        if (newState == null || newState == currentState) {
            return;
        }
        this.previousState = this.currentState;
        this.currentState = newState;
    }

    public void restorePreviousState() {
        GameState temp = this.currentState;
        this.currentState = this.previousState;
        this.previousState = temp;
    }

    public void togglePause() {
        if (currentState == GameState.OUTDOOR_DRIVING || currentState == GameState.INDOOR_SHOPPING) {
            setState(GameState.PAUSED);
        } else if (currentState == GameState.PAUSED) {
            restorePreviousState();
        }
    }

    public GameState getCurrentState() {
        return currentState;
    }

    public GameState getPreviousState() {
        return previousState;
    }

    public boolean isGameplayActive() {
        return currentState == GameState.OUTDOOR_DRIVING || currentState == GameState.INDOOR_SHOPPING;
    }
}