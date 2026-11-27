package com.barkexpress.core;

public final class GameConfig {
    public static final String WINDOW_TITLE = "Bark Express";
    public static final int DEFAULT_WIDTH = 1280;
    public static final int DEFAULT_HEIGHT = 720;
    public static final int MIN_WIDTH = 960;
    public static final int MIN_HEIGHT = 540;

    public static final int TARGET_FPS = 60;
    public static final int FRAME_DELAY_MS = 1000 / TARGET_FPS;
    public static final double MAX_DELTA_SECONDS = 0.05;

    public static final double DEFAULT_INTERACT_RANGE = 72.0;

    private GameConfig() {
    }
}