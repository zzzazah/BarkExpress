package com.barkexpress.utils;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

public class AssetLoader {
    private static final Map<String, BufferedImage> IMAGE_CACHE = new HashMap<>();

    private AssetLoader() {
    }

    public static BufferedImage loadImage(String relativeAssetPath) {
        if (IMAGE_CACHE.containsKey(relativeAssetPath)) {
            return IMAGE_CACHE.get(relativeAssetPath);
        }

        String fullPath = "/assets/" + relativeAssetPath;
        try (InputStream stream = AssetLoader.class.getResourceAsStream(fullPath)) {
            if (stream == null) {
                return null;
            }
            BufferedImage image = ImageIO.read(stream);
            IMAGE_CACHE.put(relativeAssetPath, image);
            return image;
        } catch (IOException e) {
            System.err.println("Failed to load image asset: " + fullPath + " -> " + e.getMessage());
            return null;
        }
    }
}