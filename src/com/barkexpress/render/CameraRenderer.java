package com.barkexpress.render;

import java.awt.Graphics2D;
import com.barkexpress.core.GameController;

public abstract class CameraRenderer {
    public abstract void render(Graphics2D g2d, int width, int height, GameController controller);
}