package edu.snhu.cs360_project_madison_sumner;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Item {
    private int id;
    private String name;
    private int quantity;
    private LocalDate createdAt;
    //testing changes
    // Constructor for creating a new item in memory
    public Item(String name, int quantity) {
        this.name = name;
        this.quantity = quantity;
        this.createdAt = LocalDate.now();
    }

    // Constructor for items loaded from the database
    public Item(int id, String name, int quantity, String createdAtStr) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;

        // Parse SQLite date string ("YYYY-MM-DD HH:MM:SS") into LocalDate
        if (createdAtStr != null && !createdAtStr.isEmpty()) {
            this.createdAt = LocalDate.parse(createdAtStr.substring(0, 10)); // take only date part
        } else {
            this.createdAt = LocalDate.now();
        }
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }

    public String getFormattedCreatedAt() {
        return createdAt.format(DateTimeFormatter.ofPattern("MM/dd/yyyy"));
    }
}
