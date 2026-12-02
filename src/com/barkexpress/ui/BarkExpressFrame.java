package com.barkexpress.ui;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.barkexpress.assets.SoundEffects;
import com.barkexpress.assets.SpriteManager;
import com.barkexpress.core.*;

public class BarkExpressFrame extends JFrame {
    private final GameController controller;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel rootContainer = new JPanel(cardLayout);
    private final GamePanel gamePanel;

    private JTextField nameField;
    private JTextField goalField;
    private Color selectedHelmetColor = new Color(77, 166, 255);
    private JLabel completionSummaryLabel;
    private DefaultTableModel historyTableModel;

    public BarkExpressFrame() {
        super("Bark Express — Town Grocery Delivery");
        this.controller = new GameController();
        this.gamePanel = new GamePanel(controller, this::syncScreenWithState);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 720);
        setResizable(false);
        setLocationRelativeTo(null);

        rootContainer.add(buildMainMenuPanel(), "MENU");
        rootContainer.add(buildNewGameSetupPanel(), "NEW_GAME_SETUP");
        rootContainer.add(buildTutorialPanel(), "TUTORIAL");
        rootContainer.add(buildSettingsPanel(), "SETTINGS");
        rootContainer.add(gamePanel, "GAMEPLAY");
        rootContainer.add(buildPauseMenuPanel(), "PAUSED");
        rootContainer.add(buildHistoryTablePanel(), "SHIFT_HISTORY");
        rootContainer.add(buildShiftCompletePanel(), "SHIFT_COMPLETE");

        add(rootContainer);
        syncScreenWithState();
    }

    private void syncScreenWithState() {
        GameState st = controller.getState();
        switch (st) {
            case MENU -> cardLayout.show(rootContainer, "MENU");
            case NEW_GAME_SETUP -> cardLayout.show(rootContainer, "NEW_GAME_SETUP");
            case TUTORIAL -> cardLayout.show(rootContainer, "TUTORIAL");
            case SETTINGS -> cardLayout.show(rootContainer, "SETTINGS");
            case ORDER_MODAL, OUTDOOR_DRIVING, FULL_MAP, INDOOR_SHOPPING, PRODUCT_INSPECT, DELIVERY_CONFIRM, REWARDS_MODAL -> {
                cardLayout.show(rootContainer, "GAMEPLAY");
                gamePanel.requestFocusInWindow();
            }
            case PAUSED -> cardLayout.show(rootContainer, "PAUSED");
            case SHIFT_HISTORY -> {
                refreshHistoryTable();
                cardLayout.show(rootContainer, "SHIFT_HISTORY");
            }
            case SHIFT_COMPLETE -> {
                refreshCompletionCard();
                cardLayout.show(rootContainer, "SHIFT_COMPLETE");
            }
        }
    }

    private static class ScenicBackdropPanel extends JPanel {
        private double animTick = 0.0;

        public ScenicBackdropPanel(LayoutManager layout) {
            super(layout);
            Timer t = new Timer(30, e -> {
                animTick += 0.03;
                if (isShowing()) repaint();
            });
            t.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int seaY = (int) (h * 0.42);
            int grassY = (int) (h * 0.68);
            int roadY = (int) (h * 0.80);

            GradientPaint sky = new GradientPaint(0, 0, new Color(86, 128, 184), 0, seaY, new Color(242, 198, 148));
            g2d.setPaint(sky);
            g2d.fillRect(0, 0, w, seaY);

            g2d.setColor(new Color(255, 244, 232, 200));
            for (int i = 0; i < 6; i++) {
                int cx = ((int) (i * 250 + animTick * 12) % (w + 260)) - 120;
                int cy = 48 + (i % 3) * 34;
                g2d.fillOval(cx, cy, 130, 62);
                g2d.fillOval(cx + 45, cy - 22, 110, 74);
                g2d.fillOval(cx + 95, cy + 6, 105, 54);
            }

            drawMenuTurbine(g2d, 250, seaY + 4, 155, animTick);
            drawMenuTurbine(g2d, w - 260, seaY + 6, 175, animTick + 1.4);

            g2d.setColor(new Color(118, 178, 209));
            g2d.fillRect(0, seaY, w, grassY - seaY);
            g2d.setColor(new Color(245, 252, 252, 180));
            for (int i = 0; i < 55; i++) {
                int sx = (i * 113 + (i % 5) * 29) % (w - 40) + 10;
                int sy = seaY + 14 + (i * 19) % Math.max(10, grassY - seaY - 24);
                g2d.fillRoundRect(sx, sy, 22 + (i % 3) * 14, 3, 2, 2);
            }

            g2d.setColor(new Color(114, 174, 88));
            g2d.fillRect(0, grassY, w, h - grassY);

            g2d.setColor(new Color(54, 52, 56));
            g2d.fillRect(0, roadY, w, 46);
            g2d.setColor(new Color(242, 202, 64));
            for (int dx = 20; dx < w; dx += 60) {
                g2d.fillRect(dx, roadY + 21, 30, 4);
            }

            int riderX = ((int) (animTick * 95) % (w + 180)) - 140;
            int frame = ((int) (animTick * 10) % 2 == 0) ? 1 : 2;
            BufferedImage rider = SpriteManager.getSprite("bulldog_side_" + frame);
            g2d.drawImage(rider, riderX, roadY - 58, 120, 96, null);
        }

        private void drawMenuTurbine(Graphics2D g2d, int x, int baseY, int towerH, double timeSec) {
            Color bladeCol = new Color(214, 234, 240);
            Color outline = new Color(96, 128, 142);
            g2d.setStroke(new BasicStroke(2f));
            g2d.setColor(bladeCol);
            g2d.fillPolygon(new int[]{x - 6, x - 3, x + 3, x + 6}, new int[]{baseY, baseY - towerH, baseY - towerH, baseY}, 4);
            g2d.setColor(outline);
            g2d.drawPolygon(new int[]{x - 6, x - 3, x + 3, x + 6}, new int[]{baseY, baseY - towerH, baseY - towerH, baseY}, 4);

            AffineTransform old = g2d.getTransform();
            g2d.translate(x, baseY - towerH);
            g2d.rotate(timeSec * 0.65);
            for (int b = 0; b < 3; b++) {
                g2d.rotate(Math.PI * 2.0 / 3.0);
                g2d.setColor(bladeCol);
                g2d.fillPolygon(new int[]{-4, 0, 4}, new int[]{0, -86, 0}, 3);
                g2d.setColor(outline);
                g2d.drawPolygon(new int[]{-4, 0, 4}, new int[]{0, -86, 0}, 3);
            }
            g2d.setTransform(old);
        }
    }

    private JPanel createStyledCardPanel() {
        return new ScenicBackdropPanel(new GridBagLayout());
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = getModel().isRollover() ? bg.brighter() : bg;
                g2.setColor(new Color(46, 34, 31));
                g2.fillRoundRect(3, 4, getWidth() - 4, getHeight() - 4, 18, 18);
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 18, 18);
                g2.setColor(new Color(46, 34, 31));
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawRoundRect(0, 0, getWidth() - 4, getHeight() - 4, 18, 18);

                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth() - 4 - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() - 4 + fm.getAscent() - fm.getDescent()) / 2;
                g2.setColor(Color.WHITE);
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(260, 46));
        btn.setMaximumSize(new Dimension(260, 46));
        return btn;
    }

    private JPanel buildMainMenuPanel() {
        ScenicBackdropPanel panel = new ScenicBackdropPanel(null);

        JComponent logo = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color coral = new Color(214, 66, 38);
                Color ink = new Color(46, 34, 31);

                g2.setFont(new Font("SansSerif", Font.BOLD, 74));
                String mainWord = "BARK";
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(mainWord)) / 2 - 36;
                int y = 78;

                g2.setColor(ink);
                g2.drawString(mainWord, x + 4, y + 4);
                g2.setColor(coral);
                g2.drawString(mainWord, x, y);

                g2.setFont(new Font("SansSerif", Font.BOLD, 30));
                String subWord = "EXPRESS";
                int sx = x + 36;
                int sy = y + 36;
                g2.setColor(ink);
                g2.drawString(subWord, sx + 2, sy + 2);
                g2.setColor(coral);
                g2.drawString(subWord, sx, sy);

                int bx = x + fm.stringWidth(mainWord) + 16;
                int by = 18;
                g2.setColor(new Color(252, 245, 228));
                g2.fillRoundRect(bx, by, 76, 86, 28, 28);
                g2.setColor(coral);
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(bx, by, 76, 86, 28, 28);
                BufferedImage mini = SpriteManager.getSprite("bulldog_straight_1");
                g2.drawImage(mini, bx + 10, by + 10, 56, 66, null);
            }
        };
        logo.setBounds(340, 26, 600, 130);
        panel.add(logo);

        JPanel btnColumn = new JPanel();
        btnColumn.setOpaque(false);
        btnColumn.setLayout(new BoxLayout(btnColumn, BoxLayout.Y_AXIS));
        btnColumn.setBounds(510, 175, 260, 245);

        JButton newGameBtn = createStyledButton("Play Shift", new Color(214, 66, 38));
        newGameBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        newGameBtn.addActionListener(e -> {
            SoundEffects.playClick();
            controller.setState(GameState.NEW_GAME_SETUP);
            syncScreenWithState();
        });

        JButton tutorialBtn = createStyledButton("Tutorial & Controls", new Color(84, 158, 184));
        tutorialBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        tutorialBtn.addActionListener(e -> {
            SoundEffects.playClick();
            controller.setState(GameState.TUTORIAL);
            syncScreenWithState();
        });

        JButton settingsBtn = createStyledButton("Settings", new Color(196, 138, 84));
        settingsBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        settingsBtn.addActionListener(e -> {
            SoundEffects.playClick();
            controller.setState(GameState.SETTINGS);
            syncScreenWithState();
        });

        JButton exitBtn = createStyledButton("Exit", new Color(118, 128, 134));
        exitBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        exitBtn.addActionListener(e -> System.exit(0));

        btnColumn.add(newGameBtn);
        btnColumn.add(Box.createVerticalStrut(12));
        btnColumn.add(tutorialBtn);
        btnColumn.add(Box.createVerticalStrut(12));
        btnColumn.add(settingsBtn);
        btnColumn.add(Box.createVerticalStrut(12));
        btnColumn.add(exitBtn);

        panel.add(btnColumn);
        return panel;
    }

    /**
     * Garage Character Setup Screen (Reference Screenshot 195114.jpg: Live Bulldog + Helmet Color Swatches + Driver Form!)
     */
    private JPanel buildNewGameSetupPanel() {
        JPanel garagePanel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();

                // Warm Spotlighted Garage Wall & Floor
                GradientPaint wall = new GradientPaint(0, 0, new Color(62, 54, 48), 0, h * 0.72f, new Color(98, 82, 68));
                g2.setPaint(wall);
                g2.fillRect(0, 0, w, (int) (h * 0.72));

                g2.setColor(new Color(48, 44, 42));
                g2.fillRect(0, (int) (h * 0.72), w, (int) (h * 0.28));

                // Overhead Warm Garage Spotlight Cone over Bulldog on Scooter
                g2.setColor(new Color(255, 224, 156, 48));
                g2.fillPolygon(new int[]{w / 2 + 120, w / 2 + 320, w / 2 + 460, w / 2 - 20}, new int[]{0, 0, (int) (h * 0.82), (int) (h * 0.82)}, 4);

                // Large Live Bulldog + Scooter Preview on the Right Side
                BufferedImage preview = SpriteManager.getSprite("bulldog_side_1");
                g2.drawImage(preview, w / 2 + 60, (int) (h * 0.25), 340, 272, null);
            }
        };

        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBackground(new Color(252, 245, 228, 245));
        formCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(46, 34, 31), 3),
            BorderFactory.createEmptyBorder(22, 30, 22, 30)
        ));
        formCard.setBounds(110, 120, 420, 470);

        JLabel header = new JLabel("Driver & Helmet Setup");
        header.setFont(new Font("SansSerif", Font.BOLD, 24));
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        nameField = new JTextField("Barnaby");
        nameField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        nameField.setMaximumSize(new Dimension(360, 52));
        nameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        nameField.setBorder(BorderFactory.createTitledBorder("Pick a Bulldog Driver Name"));

        goalField = new JTextField("3");
        goalField.setFont(new Font("SansSerif", Font.PLAIN, 15));
        goalField.setMaximumSize(new Dimension(360, 52));
        goalField.setAlignmentX(Component.LEFT_ALIGNMENT);
        goalField.setBorder(BorderFactory.createTitledBorder("Target Deliveries (1 - 10)"));

        JLabel colorLbl = new JLabel("Helmet Color:");
        colorLbl.setFont(new Font("SansSerif", Font.BOLD, 14));
        colorLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel swatchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        swatchRow.setOpaque(false);
        swatchRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        swatchRow.setMaximumSize(new Dimension(360, 48));

        Color[] palette = {
            new Color(77, 166, 255),  // Sky Blue
            new Color(219, 68, 55),   // Coral Red
            new Color(247, 201, 72),  // Sunshine Yellow
            new Color(72, 184, 118),  // Mint Green
            new Color(148, 92, 214),  // Royal Purple
            new Color(245, 242, 235)  // Cream White
        };

        for (Color c : palette) {
            JButton swatch = new JButton();
            swatch.setPreferredSize(new Dimension(34, 34));
            swatch.setBackground(c);
            swatch.setBorder(BorderFactory.createLineBorder(new Color(46, 34, 31), 2));
            swatch.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            swatch.addActionListener(e -> {
                selectedHelmetColor = c;
                SpriteManager.setActiveHelmetColor(c);
                SoundEffects.playClick();
                garagePanel.repaint();
            });
            swatchRow.add(swatch);
        }

        JButton startBtn = createStyledButton("Play", new Color(214, 66, 38));
        startBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        startBtn.addActionListener(e -> {
            try {
                String enteredName = nameField.getText().trim();
                if (enteredName.isEmpty()) {
                    throw new IllegalArgumentException("Please enter a name for your bulldog driver.");
                }
                int goal = Integer.parseInt(goalField.getText().trim());
                if (goal < 1 || goal > 10) {
                    throw new IllegalArgumentException("Target deliveries must be between 1 and 10.");
                }
                controller.startNewShift(enteredName, goal, selectedHelmetColor);
                syncScreenWithState();
            } catch (NumberFormatException ex) {
                controller.showErrorDialog("Invalid number! Please enter a whole number from 1 to 10 for Target Deliveries.");
            } catch (IllegalArgumentException ex) {
                controller.showErrorDialog(ex.getMessage());
            }
        });

        JButton backBtn = createStyledButton("Back", new Color(118, 128, 134));
        backBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        backBtn.addActionListener(e -> {
            controller.setState(GameState.MENU);
            syncScreenWithState();
        });

        formCard.add(header);
        formCard.add(Box.createVerticalStrut(14));
        formCard.add(nameField);
        formCard.add(Box.createVerticalStrut(12));
        formCard.add(goalField);
        formCard.add(Box.createVerticalStrut(14));
        formCard.add(colorLbl);
        formCard.add(swatchRow);
        formCard.add(Box.createVerticalStrut(18));
        formCard.add(startBtn);
        formCard.add(Box.createVerticalStrut(10));
        formCard.add(backBtn);

        garagePanel.add(formCard);
        return garagePanel;
    }

    private JPanel buildTutorialPanel() {
        JPanel panel = createStyledCardPanel();
        JPanel card = new JPanel(new BorderLayout(16, 16));
        card.setBackground(new Color(252, 245, 228));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(46, 34, 31), 3),
            BorderFactory.createEmptyBorder(24, 32, 24, 32)
        ));

        JLabel title = new JLabel("How to Play Bark Express", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));

        JLabel body = new JLabel(
            "<html><body style='width: 540px; font-size: 13px;'>"
            + "<b>1. Open Your Smartphone App ([P] or Click Phone):</b> Tap the <b>BarkExpress</b> app icon to inspect incoming orders and click <b>Accept</b> (or <b>Skip</b>).<br><br>"
            + "<b>2. Ride Your Scooter (Third-Person):</b> Use <b>W / S</b> to accelerate/reverse, <b>A / D</b> to steer, <b>SPACE</b> to brake, <b>SHIFT</b> to drift, and <b>H</b> to honk! Follow the GPS to the glowing yellow beacon.<br><br>"
            + "<b>3. Shop & Checkout Indoors (First-Person):</b> Press <b>E</b> at the store door to enter. Walk down aisles, press <b>E</b> at shelves to collect listed items, then walk to the <b>CHECKOUT Cashier Counter</b> and press <b>E</b> to pay & bag your groceries before exiting!<br><br>"
            + "<b>4. Deliver & Build Streaks:</b> Ride to the customer's porch beacon and press <b>E</b> to earn coins + delivery streak bonuses!"
            + "</body></html>"
        );

        JButton backBtn = createStyledButton("Back", new Color(84, 158, 184));
        backBtn.addActionListener(e -> {
            controller.setState(GameState.MENU);
            syncScreenWithState();
        });

        card.add(title, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(backBtn, BorderLayout.SOUTH);
        panel.add(card);
        return panel;
    }

    private JPanel buildSettingsPanel() {
        JPanel panel = createStyledCardPanel();
        JPanel card = new JPanel(new GridLayout(4, 1, 12, 12));
        card.setBackground(new Color(252, 245, 228));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(46, 34, 31), 3),
            BorderFactory.createEmptyBorder(26, 40, 26, 40)
        ));

        JLabel title = new JLabel("Game Settings", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));

        JSlider volumeSlider = new JSlider(0, 100, (int) (SoundEffects.getVolume() * 100));
        volumeSlider.setBorder(BorderFactory.createTitledBorder("Sound Effects Volume"));
        volumeSlider.setBackground(new Color(252, 245, 228));
        volumeSlider.addChangeListener(e -> SoundEffects.setVolume(volumeSlider.getValue() / 100f));

        JCheckBox muteBox = new JCheckBox("Mute All Sound Effects", SoundEffects.isMuted());
        muteBox.setBackground(new Color(252, 245, 228));
        muteBox.setFont(new Font("SansSerif", Font.BOLD, 14));
        muteBox.addActionListener(e -> SoundEffects.setMuted(muteBox.isSelected()));

        JButton backBtn = createStyledButton("Save & Back", new Color(214, 66, 38));
        backBtn.addActionListener(e -> {
            SoundEffects.playClick();
            controller.setState(GameState.MENU);
            syncScreenWithState();
        });

        card.add(title);
        card.add(volumeSlider);
        card.add(muteBox);
        card.add(backBtn);
        panel.add(card);
        return panel;
    }

    private JPanel buildPauseMenuPanel() {
        JPanel panel = createStyledCardPanel();
        JPanel card = new JPanel(new GridLayout(4, 1, 12, 12));
        card.setBackground(new Color(252, 245, 228));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(46, 34, 31), 3),
            BorderFactory.createEmptyBorder(28, 44, 28, 44)
        ));

        JLabel title = new JLabel("Game Paused", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));

        JButton resumeBtn = createStyledButton("Resume Gameplay", new Color(214, 66, 38));
        resumeBtn.addActionListener(e -> {
            controller.togglePause();
            syncScreenWithState();
        });

        JButton historyBtn = createStyledButton("Delivery Log (JTable)", new Color(84, 158, 184));
        historyBtn.addActionListener(e -> {
            controller.setState(GameState.SHIFT_HISTORY);
            syncScreenWithState();
        });

        JButton quitBtn = createStyledButton("Quit to Main Menu", new Color(118, 128, 134));
        quitBtn.addActionListener(e -> {
            controller.setState(GameState.MENU);
            syncScreenWithState();
        });

        card.add(title);
        card.add(resumeBtn);
        card.add(historyBtn);
        card.add(quitBtn);
        panel.add(card);
        return panel;
    }

    private JPanel buildHistoryTablePanel() {
        JPanel panel = createStyledCardPanel();
        JPanel card = new JPanel(new BorderLayout(12, 12));
        card.setBackground(new Color(252, 245, 228));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(46, 34, 31), 3),
            BorderFactory.createEmptyBorder(20, 28, 20, 28)
        ));

        JLabel title = new JLabel("Completed Deliveries Log", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));

        String[] cols = {"Order ID", "Market", "Customer Address", "Basket Size", "Payout"};
        historyTableModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(historyTableModel);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(620, 260));

        JButton backBtn = createStyledButton("Back", new Color(214, 66, 38));
        backBtn.addActionListener(e -> {
            controller.setState(GameState.PAUSED);
            syncScreenWithState();
        });

        card.add(title, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        card.add(backBtn, BorderLayout.SOUTH);
        panel.add(card);
        return panel;
    }

    private void refreshHistoryTable() {
        historyTableModel.setRowCount(0);
        for (String[] row : controller.getOrderManager().getDeliveryHistory()) {
            historyTableModel.addRow(row);
        }
    }

    private JPanel buildShiftCompletePanel() {
        JPanel panel = createStyledCardPanel();
        JPanel card = new JPanel(new BorderLayout(16, 16));
        card.setBackground(new Color(252, 245, 228));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(46, 34, 31), 3),
            BorderFactory.createEmptyBorder(28, 44, 28, 44)
        ));

        JLabel title = new JLabel("Shift Complete! Great Job!", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(new Color(56, 142, 60));

        completionSummaryLabel = new JLabel("", SwingConstants.CENTER);
        completionSummaryLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));

        JButton menuBtn = createStyledButton("Return to Main Menu", new Color(214, 66, 38));
        menuBtn.addActionListener(e -> {
            controller.setState(GameState.MENU);
            syncScreenWithState();
        });

        card.add(title, BorderLayout.NORTH);
        card.add(completionSummaryLabel, BorderLayout.CENTER);
        card.add(menuBtn, BorderLayout.SOUTH);
        panel.add(card);
        return panel;
    }

    private void refreshCompletionCard() {
        completionSummaryLabel.setText(
            "<html><center>"
            + "<b>Driver:</b> " + controller.getPlayer().getName() + "<br>"
            + "<b>Deliveries Completed:</b> " + controller.getPlayer().getCompletedDeliveries() + "<br>"
            + "<b>Best Delivery Streak:</b> x" + controller.getDeliveryStreak() + "<br>"
            + "<b>Total Coins Earned:</b> " + controller.getPlayer().getCoins() + " Coins"
            + "</center></html>"
        );
    }
}