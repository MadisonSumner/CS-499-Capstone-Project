package edu.snhu.cs360_project_madison_sumner.Infrastructure;

import android.content.Context;

import java.util.Collections;
import java.util.List;

import edu.snhu.cs360_project_madison_sumner.Domain.InventoryItem;

public class InventoryRepository implements IInventoryRepository {
    private final InventoryDbContext inventoryDbContext;

    public InventoryRepository(Context context) {
        this.inventoryDbContext = new InventoryDbContext(context);
    }

    @Override
    public List<InventoryItem> getAllItems() {
        return this.inventoryDbContext.getAllInventoryItems();
    }

    @Override
    public InventoryItem getItemById(int id) {
        return this.inventoryDbContext.getInventoryItem(id);
    }

    @Override
    public InventoryItem getItemByName(String name) {
        return this.inventoryDbContext.getInventoryItem(name);
    }

    @Override
    public void addItem(InventoryItem item) {
        this.inventoryDbContext.addInventoryItem(
                item.getName(),
                item.getQuantity(),
                item.getLowStockThreshold()
        );
    }

    @Override
    public void updateItem(InventoryItem item) {
        this.inventoryDbContext.updateInventoryItem(item);
    }

    @Override
    public void deleteItem(int id) {
        this.inventoryDbContext.deleteInventoryItem(id);
    }
}
