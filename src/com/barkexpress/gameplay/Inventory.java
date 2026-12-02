package com.barkexpress.gameplay;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Inventory {
    private final List<GroceryItem> items = new ArrayList<>();

    public void addItem(GroceryItem item) {
        if (item != null) {
            items.add(item);
        }
    }

    public boolean containsItem(GroceryItem target) {
        return items.contains(target);
    }

    public boolean containsAll(List<GroceryItem> required) {
        for (GroceryItem req : required) {
            if (!items.contains(req)) return false;
        }
        return true;
    }

    public void clear() {
        items.clear();
    }

    public List<GroceryItem> getItems() {
        return Collections.unmodifiableList(items);
    }
}