package com.barkexpress.core;

import java.awt.Color;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;
import javax.swing.JOptionPane;
import com.barkexpress.assets.SoundEffects;
import com.barkexpress.assets.SpriteManager;
import com.barkexpress.entities.PlayerCharacter;
import com.barkexpress.gameplay.*;
import com.barkexpress.gps.GPSNavigator;
import com.barkexpress.render.*;
import com.barkexpress.world.*;

public class GameController {
    private GameState state = GameState.MENU;
    private GameState previousState = GameState.MENU;

    private final TownWorld townWorld;
    private final PlayerCharacter player;
    private final OrderManager orderManager;
    private final GPSNavigator gpsNavigator;

    private final ThirdPersonOutdoorRenderer outdoorRenderer = new ThirdPersonOutdoorRenderer();
    private final FirstPersonStoreRenderer storeRenderer = new FirstPersonStoreRenderer();
    private CameraRenderer activeRenderer = outdoorRenderer;

    private GroceryMarket activeMarket;
    private double indoorX = 4.5;
    private double indoorY = 1.5;
    private double indoorAngle = Math.PI / 2.0;
    private boolean checkedOutAtCashier = false;

    private int targetDeliveries = 3;
    private int deliveryStreak = 0;
    private String statusBanner = "";
    private double bannerTimer = 0.0;
    private double hornCooldown = 0.0;

    private final Set<Integer> pressedKeys = new HashSet<>();

    public GameController() {
        this.townWorld = new TownWorld();
        this.player = new PlayerCharacter("Barnaby", 900, 900);
        this.orderManager = new OrderManager(townWorld.getMarkets(), townWorld.getHouses());
        this.gpsNavigator = new GPSNavigator(townWorld.getRoadGraph());
    }

    public void startNewShift(String driverName, int deliveriesGoal, Color helmetColor) {
        SpriteManager.setActiveHelmetColor(helmetColor);
        player.getScooter().setHelmetColor(helmetColor);
        player.setName(driverName);
        player.setX(900);
        player.setY(900);
        player.getScooter().setX(900);
        player.getScooter().setY(900);
        player.getScooter().setSpeed(0);
        player.getScooter().setHeading(-Math.PI / 2.0);
        player.setRidingScooter(true);
        player.getInventory().clear();

        this.targetDeliveries = deliveriesGoal;
        this.deliveryStreak = 0;
        this.activeRenderer = outdoorRenderer;

        // Queue first order on the smartphone home screen (just like the reference game!)
        orderManager.generateNextOrder();
        gpsNavigator.showAppHome();
        showBanner("Open BarkExpress on your phone [P] to receive your first job!", 4.5);
        setState(GameState.OUTDOOR_DRIVING);
    }

    public void handlePhoneActionKey() {
        if (state != GameState.OUTDOOR_DRIVING) return;
        if (gpsNavigator.getPhoneScreen() == GPSNavigator.PhoneScreen.APP_HOME) {
            gpsNavigator.presentIncomingOrder();
        } else if (gpsNavigator.getPhoneScreen() == GPSNavigator.PhoneScreen.INCOMING_ORDER) {
            acceptCurrentOrder();
        }
    }

    public void skipCurrentOrder() {
        SoundEffects.playClick();
        orderManager.generateNextOrder();
        gpsNavigator.presentIncomingOrder();
        showBanner("Skipped job — new order received on phone!", 2.0);
    }

    public void acceptCurrentOrder() {
        GroceryOrder order = orderManager.getActiveOrder();
        if (order != null) {
            order.markAccepted();
            SoundEffects.playClick();
            gpsNavigator.setDestination(
                player.getX(), player.getY(),
                order.getTargetMarket().getDoorX(),
                order.getTargetMarket().getDoorY(),
                order.getTargetMarket().getBuildingName()
            );
            showBanner("Order Accepted! Follow GPS to " + order.getTargetMarket().getBuildingName(), 3.0);
            setState(GameState.OUTDOOR_DRIVING);
        }
    }

    public void enterStore(GroceryMarket market) {
        if (gpsNavigator.getPhoneScreen() != GPSNavigator.PhoneScreen.NAVIGATION_MAP) {
            showBanner("Accept an order on your BarkExpress phone [P] first!", 2.5);
            return;
        }
        this.activeMarket = market;
        this.checkedOutAtCashier = false;
        player.setRidingScooter(false);
        player.getScooter().setSpeed(0);
        this.indoorX = 4.5;
        this.indoorY = 1.6;
        this.indoorAngle = Math.PI / 2.0;
        this.activeRenderer = storeRenderer;
        setState(GameState.INDOOR_SHOPPING);
    }

    public void exitStoreToScooter() {
        SoundEffects.playDoorChime();
        player.setRidingScooter(true);
        this.activeRenderer = outdoorRenderer;

        GroceryOrder order = orderManager.getActiveOrder();
        if (order != null && order.isShoppingComplete(player.getInventory()) && checkedOutAtCashier) {
            gpsNavigator.setDestination(
                player.getX(), player.getY(),
                order.getDeliveryHouse().getDoorX(),
                order.getDeliveryHouse().getDoorY(),
                order.getDeliveryHouse().getAddress()
            );
            showBanner("Checked out! Deliver groceries to " + order.getDeliveryHouse().getAddress(), 3.5);
        } else if (order != null && order.isShoppingComplete(player.getInventory()) && !checkedOutAtCashier) {
            showBanner("Reminder: Check out at the store cashier counter before delivering!", 3.5);
        }
        setState(GameState.OUTDOOR_DRIVING);
    }

    public void attemptDelivery(CustomerHouse house) {
        GroceryOrder order = orderManager.getActiveOrder();
        if (order == null || !order.isAccepted() || !order.getDeliveryHouse().equals(house)) {
            showBanner("No active order for this house.", 2.5);
            return;
        }
        if (!order.isShoppingComplete(player.getInventory())) {
            showBanner("Missing items! Shop at " + order.getTargetMarket().getBuildingName() + " first.", 3.0);
            return;
        }
        if (!checkedOutAtCashier) {
            showBanner("You must check out at the market's Cashier Counter first!", 3.0);
            return;
        }
        if (orderManager.completeDelivery(player)) {
            deliveryStreak++;
            int streakBonus = deliveryStreak * 5;
            player.addCoins(streakBonus);
            SoundEffects.playDeliverySuccess();

            if (player.getCompletedDeliveries() >= targetDeliveries) {
                setState(GameState.SHIFT_COMPLETE);
            } else {
                showBanner("Delivered! +" + (order.getRewardCoins() + streakBonus) + " Coins (Streak x" + deliveryStreak + ")! New job on phone!", 4.5);
                orderManager.generateNextOrder();
                gpsNavigator.presentIncomingOrder();
            }
        }
    }

    public void update(double dt) {
        if (hornCooldown > 0) hornCooldown -= dt;
        if (bannerTimer > 0) {
            bannerTimer -= dt;
            if (bannerTimer <= 0) statusBanner = "";
        }

        if (state == GameState.OUTDOOR_DRIVING) {
            updateOutdoorDriving(dt);
        } else if (state == GameState.INDOOR_SHOPPING) {
            updateIndoorShopping(dt);
        }
    }

    private void updateOutdoorDriving(double dt) {
        double throttle = 0.0;
        if (isKeyDown(KeyEvent.VK_W) || isKeyDown(KeyEvent.VK_UP)) throttle += 1.0;
        if (isKeyDown(KeyEvent.VK_S) || isKeyDown(KeyEvent.VK_DOWN)) throttle -= 1.0;

        double steer = 0.0;
        if (isKeyDown(KeyEvent.VK_A) || isKeyDown(KeyEvent.VK_LEFT)) steer -= 1.0;
        if (isKeyDown(KeyEvent.VK_D) || isKeyDown(KeyEvent.VK_RIGHT)) steer += 1.0;

        boolean braking = isKeyDown(KeyEvent.VK_SPACE);
        boolean drifting = isKeyDown(KeyEvent.VK_SHIFT) && Math.abs(steer) > 0.1;

        if (isKeyDown(KeyEvent.VK_H) && hornCooldown <= 0) {
            hornCooldown = 0.45;
            SoundEffects.playHorn();
            showBanner("Beep-beep!", 0.8);
        }

        player.getScooter().setBraking(braking);
        player.getScooter().setDrifting(drifting);
        player.getScooter().setSteerTilt(steer);

        if (braking) {
            player.getScooter().applyBrake(dt);
        } else if (throttle != 0.0) {
            player.getScooter().accelerate(throttle, dt);
        } else {
            player.getScooter().applyFriction(dt);
        }

        if (steer != 0.0) {
            player.getScooter().steer(steer, dt);
        }

        double oldX = player.getScooter().getX();
        double oldY = player.getScooter().getY();
        player.update(dt);

        if (townWorld.collidesWithSolid(player.getX(), player.getY(), 16.0)) {
            player.getScooter().setX(oldX);
            player.getScooter().setY(oldY);
            player.setX(oldX);
            player.setY(oldY);
            player.getScooter().setSpeed(0);
        }

        boolean expired = gpsNavigator.update(player.getX(), player.getY(), dt);
        if (expired) {
            orderManager.generateNextOrder();
            gpsNavigator.presentIncomingOrder();
        }
    }

    private void updateIndoorShopping(double dt) {
        StoreLayout store = activeMarket.getStoreLayout();
        double turnSpeed = 2.6;
        double walkSpeed = 3.2;

        if (isKeyDown(KeyEvent.VK_A) || isKeyDown(KeyEvent.VK_LEFT)) indoorAngle -= turnSpeed * dt;
        if (isKeyDown(KeyEvent.VK_D) || isKeyDown(KeyEvent.VK_RIGHT)) indoorAngle += turnSpeed * dt;

        double move = 0.0;
        if (isKeyDown(KeyEvent.VK_W) || isKeyDown(KeyEvent.VK_UP)) move += 1.0;
        if (isKeyDown(KeyEvent.VK_S) || isKeyDown(KeyEvent.VK_DOWN)) move -= 1.0;

        if (move != 0.0) {
            double nx = indoorX + Math.cos(indoorAngle) * move * walkSpeed * dt;
            double ny = indoorY + Math.sin(indoorAngle) * move * walkSpeed * dt;
            if (store.isWalkable(nx, indoorY)) indoorX = nx;
            if (store.isWalkable(indoorX, ny)) indoorY = ny;
        }
    }

    public void handleActionKey() {
        if (state == GameState.OUTDOOR_DRIVING) {
            Interactable near = getCurrentInteractable();
            if (near != null) {
                near.interact(player, this);
            }
        } else if (state == GameState.INDOOR_SHOPPING) {
            StoreLayout store = activeMarket.getStoreLayout();
            ShelfProduct sp = store.findProductInFront(indoorX, indoorY, indoorAngle);
            if (sp != null) {
                sp.interact(player, this);
                showBanner("Collected: " + sp.getItem().getName(), 2.0);
            } else if (store.isFacingCashier(indoorX, indoorY, indoorAngle)) {
                GroceryOrder order = orderManager.getActiveOrder();
                if (order != null && order.isShoppingComplete(player.getInventory())) {
                    if (!checkedOutAtCashier) {
                        checkedOutAtCashier = true;
                        SoundEffects.playCashRegister();
                        showBanner("Checked out! Walk to the green EXIT door.", 3.0);
                    } else {
                        showBanner("Already checked out! Head to the EXIT door.", 2.0);
                    }
                } else {
                    showBanner("Collect all items on your shopping list before checking out!", 2.5);
                }
            } else if (store.isFacingExit(indoorX, indoorY, indoorAngle)) {
                exitStoreToScooter();
            }
        }
    }

    public Interactable getCurrentInteractable() {
        return townWorld.findAvailableInteraction(player);
    }

    public void toggleFullMap() {
        if (state == GameState.OUTDOOR_DRIVING && gpsNavigator.getPhoneScreen() == GPSNavigator.PhoneScreen.NAVIGATION_MAP) {
            SoundEffects.playClick();
            setState(GameState.FULL_MAP);
        } else if (state == GameState.FULL_MAP) {
            SoundEffects.playClick();
            setState(GameState.OUTDOOR_DRIVING);
        }
    }

    public void togglePause() {
        if (state == GameState.OUTDOOR_DRIVING || state == GameState.INDOOR_SHOPPING) {
            previousState = state;
            setState(GameState.PAUSED);
        } else if (state == GameState.PAUSED) {
            setState(previousState);
        }
    }

    public void setKeyPressed(int keyCode, boolean down) {
        if (down) pressedKeys.add(keyCode);
        else pressedKeys.remove(keyCode);
    }

    public boolean isKeyDown(int keyCode) {
        return pressedKeys.contains(keyCode);
    }

    public void showBanner(String msg, double seconds) {
        this.statusBanner = msg;
        this.bannerTimer = seconds;
    }

    public void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(null, message, "Bark Express Input Validation", JOptionPane.WARNING_MESSAGE);
    }

    public GameState getState() { return state; }
    public void setState(GameState state) { this.state = state; }
    public TownWorld getTownWorld() { return townWorld; }
    public PlayerCharacter getPlayer() { return player; }
    public OrderManager getOrderManager() { return orderManager; }
    public GPSNavigator getGpsNavigator() { return gpsNavigator; }
    public CameraRenderer getActiveRenderer() { return activeRenderer; }
    public GroceryMarket getActiveMarket() { return activeMarket; }
    public double getIndoorX() { return indoorX; }
    public double getIndoorY() { return indoorY; }
    public double getIndoorAngle() { return indoorAngle; }
    public boolean isCheckedOutAtCashier() { return checkedOutAtCashier; }
    public int getTargetDeliveries() { return targetDeliveries; }
    public int getDeliveryStreak() { return deliveryStreak; }
    public String getStatusBanner() { return statusBanner; }
}