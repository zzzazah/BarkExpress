package com.barkexpress.gameplay;

import java.util.*;
import com.barkexpress.entities.PlayerCharacter;
import com.barkexpress.world.CustomerHouse;
import com.barkexpress.world.GroceryMarket;

public class OrderManager {
    private final List<GroceryMarket> markets;
    private final List<CustomerHouse> houses;
    private final List<String[]> deliveryHistory = new ArrayList<>();
    private final Random random = new Random();
    private GroceryOrder activeOrder;
    private int orderCounter = 100;

    private final List<GroceryItem> catalog = List.of(
        new GroceryItem("milk", "Fresh Milk", "Dairy"),
        new GroceryItem("apple", "Red Apples", "Produce"),
        new GroceryItem("bread", "Crusty Bread", "Bakery"),
        new GroceryItem("cheese", "Cheddar Cheese", "Dairy"),
        new GroceryItem("treats", "Dog Treats", "Pet Aisle"),
        new GroceryItem("juice", "Orange Juice", "Produce")
    );

    public OrderManager(List<GroceryMarket> markets, List<CustomerHouse> houses) {
        this.markets = markets;
        this.houses = houses;
    }

    public GroceryOrder getActiveOrder() { return activeOrder; }
    public List<String[]> getDeliveryHistory() { return Collections.unmodifiableList(deliveryHistory); }

    public GroceryOrder generateNextOrder() {
        orderCounter++;
        GroceryMarket market = markets.get(random.nextInt(markets.size()));
        market.getStoreLayout().resetStock();
        CustomerHouse house = houses.get(random.nextInt(houses.size()));

        List<GroceryItem> pool = new ArrayList<>(catalog);
        Collections.shuffle(pool, random);
        int count = 2 + random.nextInt(2);
        List<GroceryItem> selected = new ArrayList<>(pool.subList(0, count));

        int reward = 45 + count * 15;
        activeOrder = new GroceryOrder("ORD-" + orderCounter, market, house, selected, reward);
        return activeOrder;
    }

    public boolean completeDelivery(PlayerCharacter player) {
        if (activeOrder == null || !activeOrder.isShoppingComplete(player.getInventory())) {
            return false;
        }
        activeOrder.markDelivered();
        player.addCoins(activeOrder.getRewardCoins());
        player.incrementDeliveries();
        player.getInventory().clear();

        deliveryHistory.add(new String[]{
            activeOrder.getOrderId(),
            activeOrder.getTargetMarket().getBuildingName(),
            activeOrder.getDeliveryHouse().getAddress(),
            activeOrder.getRequiredItems().size() + " items",
            "+" + activeOrder.getRewardCoins() + " Coins"
        });
        return true;
    }
}