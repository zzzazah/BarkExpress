package com.barkexpress.world;

import java.util.ArrayList;
import java.util.List;
import com.barkexpress.gameplay.GroceryItem;
import com.barkexpress.gameplay.ShelfProduct;

public class StoreLayout {
    // 0 = walkable floor, 1 = plaster wall, 2 = Produce, 3 = Dairy, 4 = Bakery, 5 = Pet, 6 = Cashier Counter, 9 = Exit Door
    private final int[][] grid = {
        {1, 1, 1, 1, 9, 9, 1, 1, 1, 1},
        {1, 0, 0, 0, 0, 0, 0, 6, 0, 1},
        {1, 0, 2, 0, 3, 0, 4, 0, 5, 1},
        {1, 0, 2, 0, 3, 0, 4, 0, 5, 1},
        {1, 0, 2, 0, 3, 0, 4, 0, 5, 1},
        {1, 0, 0, 0, 0, 0, 0, 0, 0, 1},
        {1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
    };

    private final List<ShelfProduct> shelfProducts = new ArrayList<>();

    public StoreLayout() {
        populateShelves();
    }

    private void populateShelves() {
        shelfProducts.clear();
        shelfProducts.add(new ShelfProduct(new GroceryItem("apple", "Crisp Red Apples", "Produce"), 2, 2));
        shelfProducts.add(new ShelfProduct(new GroceryItem("carrot", "Organic Carrots", "Produce"), 2, 4));
        shelfProducts.add(new ShelfProduct(new GroceryItem("milk", "Fresh Whole Milk", "Dairy"), 4, 2));
        shelfProducts.add(new ShelfProduct(new GroceryItem("cheese", "Cheddar Block", "Dairy"), 4, 4));
        shelfProducts.add(new ShelfProduct(new GroceryItem("bread", "Sourdough Loaf", "Bakery"), 6, 2));
        shelfProducts.add(new ShelfProduct(new GroceryItem("treats", "Crunchy Dog Biscuits", "Pet Care"), 8, 3));
    }

    public void resetStock() {
        populateShelves();
    }

    public int getWidth() { return grid[0].length; }
    public int getHeight() { return grid.length; }

    public int getCell(int gx, int gy) {
        if (gy < 0 || gy >= grid.length || gx < 0 || gx >= grid[0].length) {
            return 1;
        }
        return grid[gy][gx];
    }

    public boolean isWalkable(double wx, double wy) {
        double margin = 0.25;
        return getCell((int) (wx - margin), (int) (wy - margin)) == 0
            && getCell((int) (wx + margin), (int) (wy - margin)) == 0
            && getCell((int) (wx - margin), (int) (wy + margin)) == 0
            && getCell((int) (wx + margin), (int) (wy + margin)) == 0;
    }

    public List<ShelfProduct> getShelfProducts() { return shelfProducts; }

    public ShelfProduct findProductInFront(double px, double py, double angle) {
        double dirX = Math.cos(angle);
        double dirY = Math.sin(angle);
        ShelfProduct best = null;
        double bestDist = 1.65;

        for (ShelfProduct sp : shelfProducts) {
            double dx = (sp.getGridX() + 0.5) - px;
            double dy = (sp.getGridY() + 0.5) - py;
            double dist = Math.hypot(dx, dy);
            if (dist < bestDist && dist > 0.1) {
                double dot = (dx * dirX + dy * dirY) / dist;
                if (dot > 0.72) {
                    bestDist = dist;
                    best = sp;
                }
            }
        }
        return best;
    }

    public boolean isFacingCashier(double px, double py, double angle) {
        double checkX = px + Math.cos(angle) * 1.1;
        double checkY = py + Math.sin(angle) * 1.1;
        return getCell((int) checkX, (int) checkY) == 6;
    }

    public boolean isFacingExit(double px, double py, double angle) {
        double checkX = px + Math.cos(angle) * 1.15;
        double checkY = py + Math.sin(angle) * 1.15;
        return getCell((int) checkX, (int) checkY) == 9;
    }
}