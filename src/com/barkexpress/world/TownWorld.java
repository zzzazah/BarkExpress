package com.barkexpress.world;

import java.awt.Color;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import com.barkexpress.entities.*;
import com.barkexpress.gameplay.Interactable;
import com.barkexpress.gps.TownRoadGraph;

public class TownWorld {
    private final List<GameObject> entities = new ArrayList<>();
    private final List<Interactable> interactables = new ArrayList<>();
    private final List<GroceryMarket> markets = new ArrayList<>();
    private final List<CustomerHouse> houses = new ArrayList<>();
    private final TownRoadGraph roadGraph = new TownRoadGraph();

    public TownWorld() {
        buildConnectedTown();
    }

    private void buildConnectedTown() {
        // 3 Grocery Markets positioned right beside main avenues
        GroceryMarket freshMart = new GroceryMarket("FreshMart", "310 West Market St", 175, 760, 260, 810, new Color(217, 78, 78));
        GroceryMarket sunnyBasket = new GroceryMarket("SunnyBasket", "1500 North Pine Blvd", 1625, 210, 1540, 270, new Color(67, 184, 162));
        GroceryMarket pawsPantry = new GroceryMarket("Paws & Pantry", "900 South Main St", 1030, 1375, 950, 1435, new Color(77, 166, 255));

        addMarket(freshMart);
        addMarket(sunnyBasket);
        addMarket(pawsPantry);

        // 5 Customer Houses with porch residents
        addHouse("14 Oak Ave", 430, 185, 390, 260, new Color(89, 112, 143), "Mrs. Maple", "Thank you for the fresh groceries!");
        addHouse("88 Main St", 770, 185, 830, 260, new Color(181, 101, 77), "Mr. Barnaby", "Right on time! Woof!");
        addHouse("22 Park Ave", 1625, 770, 1540, 830, new Color(96, 145, 92), "Chloe", "You're the fastest scooter pup in town!");
        addHouse("5 Harbor Rd", 175, 1375, 260, 1435, new Color(142, 108, 158), "Captain Gus", "Splendid delivery, thank you!");
        addHouse("77 Meadow Ln", 1625, 1375, 1540, 1435, new Color(214, 145, 68), "Grandma Rose", "Have a wonderful shift, little buddy!");

        // Roadside Trees & Lush Greenery
        double[][] treeCoords = {
            {520, 480}, {680, 520}, {1120, 480}, {1280, 540},
            {520, 1080}, {680, 1280}, {1120, 1100}, {1280, 1280},
            {150, 460}, {1660, 490}, {480, 1650}, {1320, 1650},
            {440, 740}, {1360, 1040}, {740, 440}, {1060, 1360}
        };
        for (double[] tc : treeCoords) {
            entities.add(new EnvironmentProp("tree", tc[0], tc[1], true));
        }

        // Streetlamps lining intersections & avenues
        double[][] lightCoords = {
            {375, 375}, {825, 375}, {975, 375}, {1425, 375},
            {375, 825}, {825, 825}, {975, 825}, {1425, 825},
            {375, 1425}, {825, 1425}, {975, 1425}, {1425, 1425}
        };
        for (double[] lc : lightCoords) {
            entities.add(new EnvironmentProp("streetlight", lc[0], lc[1], false));
        }

        entities.add(new EnvironmentProp("bench", 750, 750, false));
        entities.add(new EnvironmentProp("bench", 1050, 1050, false));
    }

    private void addMarket(GroceryMarket market) {
        markets.add(market);
        entities.add(market);
        interactables.add(market);
    }

    private void addHouse(String addr, double x, double y, double dx, double dy, Color roof, String residentName, String greeting) {
        Customer resident = new Customer(residentName, addr, greeting, x - 35, y + 20);
        CustomerHouse house = new CustomerHouse(addr, x, y, dx, dy, roof, resident);
        houses.add(house);
        entities.add(house);
        entities.add(resident);
        interactables.add(house);
    }

    public List<GameObject> getEntities() { return entities; }
    public List<GroceryMarket> getMarkets() { return markets; }
    public List<CustomerHouse> getHouses() { return houses; }
    public TownRoadGraph getRoadGraph() { return roadGraph; }

    public Interactable findAvailableInteraction(PlayerCharacter player) {
        for (Interactable item : interactables) {
            if (item.canInteract(player)) {
                return item;
            }
        }
        return null;
    }

    public boolean collidesWithSolid(double nextX, double nextY, double radius) {
        if (nextX < 130 || nextX > 1770 || nextY < 130 || nextY > 1770) {
            return true;
        }
        Rectangle2D.Double playerBox = new Rectangle2D.Double(nextX - radius, nextY - radius, radius * 2, radius * 2);
        for (GameObject obj : entities) {
            if (obj.isSolid() && obj.getBounds().intersects(playerBox)) {
                return true;
            }
        }
        return false;
    }
}