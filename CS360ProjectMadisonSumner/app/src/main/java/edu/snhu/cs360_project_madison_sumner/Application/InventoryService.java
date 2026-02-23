package edu.snhu.cs360_project_madison_sumner.Application;

import java.util.Collections;
import java.util.List;

import edu.snhu.cs360_project_madison_sumner.Domain.Category;
import edu.snhu.cs360_project_madison_sumner.Domain.InventoryItem;
import edu.snhu.cs360_project_madison_sumner.Domain.ShoppingListService;
import edu.snhu.cs360_project_madison_sumner.Infrastructure.IInventoryRepository;

public class InventoryService {

    private final IInventoryRepository repository;
    private final ShoppingListService shoppingListService;

    public InventoryService(IInventoryRepository repository) {
        this.repository = repository;
        this.shoppingListService = new ShoppingListService();
    }

    public List<InventoryItem> getAllItems() {
        List<InventoryItem> items = repository.getAllItems();
        shoppingListService.evaluateAllItems(items);
        return items;
    }

    public void addItem(InventoryItem item) {
        repository.addItem(item);
        shoppingListService.evaluateItem(item);
    }

    public void updateItem(InventoryItem item) {
        repository.updateItem(item);
        shoppingListService.evaluateItem(item);
    }

    public List<InventoryItem> getShoppingList() {
        return shoppingListService.getShoppingList();
    }

    public List<Category> getAllCategories() {
        return repository.getAllCategories();
    }

    public void addCategory(Category category){
        repository.addCategory(category);
    }

    public Category getCategory(int id) {
        return
                repository.getCategory(id);
    }

    public void updateCategory(Category category) {
        repository.updateCategory(category);
    }

    public List<InventoryItem> getItemsByCategory(long id) {
        return repository.getItemsByCategory(id);
    }
}