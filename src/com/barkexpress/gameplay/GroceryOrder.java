package com.barkexpress.gameplay;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.barkexpress.world.CustomerHouse;
import com.barkexpress.world.GroceryMarket;

public class GroceryOrder {
    private final String orderId;
    private final GroceryMarket targetMarket;
    private final CustomerHouse deliveryHouse;
    private final List<GroceryItem> requiredItems;
    private final int rewardCoins;
    private boolean accepted;
    private boolean delivered;

    public GroceryOrder(String orderId, GroceryMarket market, CustomerHouse house, List<GroceryItem> items, int rewardCoins) {
        this.orderId = orderId;
        this.targetMarket = market;
        this.deliveryHouse = house;
        this.requiredItems = new ArrayList<>(items);
        this.rewardCoins = rewardCoins;
    }

    public String getOrderId() { return orderId; }
    public GroceryMarket getTargetMarket() { return targetMarket; }
    public CustomerHouse getDeliveryHouse() { return deliveryHouse; }
    public List<GroceryItem> getRequiredItems() { return Collections.unmodifiableList(requiredItems); }
    public int getRewardCoins() { return rewardCoins; }
    public boolean isAccepted() { return accepted; }
    public void markAccepted() { this.accepted = true; }
    public boolean isDelivered() { return delivered; }
    public void markDelivered() { this.delivered = true; }

    public boolean isShoppingComplete(Inventory inventory) {
        return inventory.containsAll(requiredItems);
    }
}