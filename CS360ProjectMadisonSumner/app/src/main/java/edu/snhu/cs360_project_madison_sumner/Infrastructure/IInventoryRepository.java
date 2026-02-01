package edu.snhu.cs360_project_madison_sumner.Infrastructure;

import java.util.List;

import edu.snhu.cs360_project_madison_sumner.Domain.InventoryItem;

public interface IInventoryRepository {
    List<InventoryItem> getAllItems();
    InventoryItem getItemById(long id);
    InventoryItem getItemByName(String name);
    void addItem(InventoryItem item);
    void updateItem(InventoryItem item);
    void deleteItem(long id);
}
