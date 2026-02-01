package edu.snhu.cs360_project_madison_sumner.Domain;

public class InventoryItem {
    private int id;
    private String name;
    private int quantity;
    private String createdAt;

    public InventoryItem(int id, String name, int quantity, String createdAt){
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.createdAt = createdAt;
    }

    public String getName() {
        return this.name;
    }

    public int getQuantity() {
        return this.quantity;
    }

    public String getFormattedCreatedAt() {
        return this.createdAt;
    }

    public InventoryItem setName(String newName) {
        this.name = newName;
        return this;
    }

    public InventoryItem setQuantity(int newQty) {
        this.quantity = newQty;
        return this;
    }

    public int getId() {
        return id;
    }
}
