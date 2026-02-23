package edu.snhu.cs360_project_madison_sumner.Domain;

public class InventoryItemFactory {
    public static InventoryItem create(String name, int quantity) {

        return new InventoryItem(
                -1, //id -1 because it represents an item not persisted in the DB
                name,
                quantity,
                null, // createdAt null because DB sets it
                1
        );
    }
}

