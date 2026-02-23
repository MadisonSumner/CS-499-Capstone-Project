package edu.snhu.cs360_project_madison_sumner.Domain;

import java.time.LocalDate;

public class InventoryItem extends Model{
    private String name;
    private int quantity;
    private int lowStockThreshold;

    private Category category;
    private static final Category DEFAULT_CATEGORY = new Category(1, "NOT FOUND", LocalDate.now().toString());
    public InventoryItem(int id, String name, int quantity, String createdAt, int lowStockThreshold) {
        this(id, name, quantity, createdAt, lowStockThreshold, DEFAULT_CATEGORY);
    }
    public InventoryItem(int id, String name, int quantity, String createdAt, int lowStockThreshold, Category category){
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.createdAt = createdAt;
        this.lowStockThreshold = lowStockThreshold;
        this.category = category;
    }

    public Category getCategory() { return category; }
    public InventoryItem setCategory(Category category) { this.category = category; return this; }

    public String getName() {
        return this.name;
    }

    public int getQuantity() {
        return this.quantity;
    }
    public int getLowStockThreshold() {
        return this.lowStockThreshold;
    }

    public String getFormattedCreatedAt() {
        return this.createdAt;
    }

    public DomainResult<InventoryItem> setName(String newName) {
        if(newName.isEmpty())
            return DomainResult.failure("Name cannot be blank");
        this.name = newName;
        return DomainResult.success(this);
    }

    public DomainResult<InventoryItem> setQuantity(int newQty) {
        if(newQty < 0)
            return DomainResult.failure("Item quantity cannot be less than 0");
        this.quantity = newQty;
        return DomainResult.success(this);
    }
    public DomainResult<InventoryItem> setThreshold(int newThreshold) {
        if(newThreshold < 0)
            return DomainResult.failure("Item threshold cannot be less than 0");
        this.lowStockThreshold = newThreshold;
        return DomainResult.success(this);
    }
}
