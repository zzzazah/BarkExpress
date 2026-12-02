package com.barkexpress;

import javax.swing.SwingUtilities;
import com.barkexpress.ui.BarkExpressFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BarkExpressFrame frame = new BarkExpressFrame();
            frame.setVisible(true);
        });
    }
}