package edu.snhu.cs360_project_madison_sumner.Infrastructure;

public final class InventoryItemTableContract {
    private InventoryItemTableContract() {}
    public static final String TABLE_NAME = "items";
    public static final String COLUMN_ITEM_ID = "id";
    public static final String COLUMN_ITEM_NAME = "name";
    public static final String COLUMN_ITEM_QUANTITY = "quantity";
    public static final String COLUMN_ITEM_CREATED_AT = "created_at";
    public static final String COLUMN_LOW_STOCK_THRESHOLD = "low_stock_threshold";
    public static final String COLUMN_CATEGORY_ID = "category_id";
}

