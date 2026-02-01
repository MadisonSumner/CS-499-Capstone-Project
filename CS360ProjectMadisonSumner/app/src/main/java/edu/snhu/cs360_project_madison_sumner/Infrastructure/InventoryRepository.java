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
        return Collections.emptyList();
    }

    @Override
    public InventoryItem getItemById(long id) {
        return null;
    }

    @Override
    public InventoryItem getItemByName(String name) {
        return null;
    }

    @Override
    public void addItem(InventoryItem item) {

    }

    @Override
    public void updateItem(InventoryItem item) {

    }

    @Override
    public void deleteItem(long id) {

    }
}
