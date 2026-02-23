package edu.snhu.cs360_project_madison_sumner.Domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class ShoppingListService {
    private final PriorityQueue<InventoryItem> shoppingList;

    public ShoppingListService() {
        shoppingList = new PriorityQueue<>(Comparator.comparingInt(
                item -> item.getQuantity() - item.getLowStockThreshold()
        ));
    }
    public void evaluateAllItems(List<InventoryItem> items) {
        shoppingList.clear();
        for (InventoryItem item : items) {
            evaluateItem(item);
        }
    }
    public void evaluateItem(InventoryItem item) {
        if (item.getQuantity() < item.getLowStockThreshold()) {
            shoppingList.add(item);
        } else {
            shoppingList.remove(item);
        }
    }

    public List<InventoryItem> getShoppingList() {
        return new ArrayList<>(shoppingList);
    }
}
