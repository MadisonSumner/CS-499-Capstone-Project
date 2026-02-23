package edu.snhu.cs360_project_madison_sumner.Infrastructure;

import java.util.List;

import edu.snhu.cs360_project_madison_sumner.Domain.Category;
import edu.snhu.cs360_project_madison_sumner.Domain.InventoryItem;

public interface IInventoryRepository {
    List<InventoryItem> getAllItems();
    InventoryItem getItemById(int id);
    InventoryItem getItemByName(String name);
    void addItem(InventoryItem item);
    void updateItem(InventoryItem item);
    void deleteItem(int id);

    List<Category> getAllCategories();

    void addCategory(Category category);

    Category getCategory(int id);

    void updateCategory(Category category);

    List<InventoryItem> getItemsByCategory(long id);
}
