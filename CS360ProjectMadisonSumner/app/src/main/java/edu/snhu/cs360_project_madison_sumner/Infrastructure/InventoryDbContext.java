package edu.snhu.cs360_project_madison_sumner.Infrastructure;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import edu.snhu.cs360_project_madison_sumner.Domain.Category;
import edu.snhu.cs360_project_madison_sumner.Domain.InventoryItem;

public class InventoryDbContext extends SQLiteOpenHelper {
    public InventoryDbContext(Context context) {
        super(
                context,
                DatabaseSchema.INVENTORY_DATABASE_NAME,
                null,
                DatabaseSchema.DATABASE_VERSION
        );
    }

    // --- Inventory Query Constants ---
    public static final String SELECT_INVENTORY_WITH_CATEGORY =
            "SELECT " +
                    "i." + InventoryItemTableContract.COLUMN_ITEM_ID + " AS item_id, " +
                    "i." + InventoryItemTableContract.COLUMN_ITEM_NAME + " AS item_name, " +
                    "i." + InventoryItemTableContract.COLUMN_ITEM_QUANTITY + " AS item_qty, " +
                    "i." + InventoryItemTableContract.COLUMN_ITEM_CREATED_AT + " AS item_createdAt, " +
                    "i." + InventoryItemTableContract.COLUMN_LOW_STOCK_THRESHOLD + " AS item_threshold, " +
                    "i." + InventoryItemTableContract.COLUMN_CATEGORY_ID + " AS item_categoryId, " +
                    "c." + CategoryTableContract.COLUMN_CATEGORY_ID + " AS category_id, " +
                    "c." + CategoryTableContract.COLUMN_CATEGORY_NAME + " AS category_name, " +
                    "c." + CategoryTableContract.COLUMN_CATEGORY_CREATED_AT + " AS category_createdAt " +
                    "FROM " + InventoryItemTableContract.TABLE_NAME + " i " +
                    "LEFT JOIN " + CategoryTableContract.TABLE_NAME + " c " +
                    "ON i." + InventoryItemTableContract.COLUMN_CATEGORY_ID + " = c." + CategoryTableContract.COLUMN_CATEGORY_ID;


    @Override
    public void onCreate(SQLiteDatabase db) {
        //Creates Category table
        String CREATE_CATEGORY_TABLE =
                "CREATE TABLE " + CategoryTableContract.TABLE_NAME + " (" +
                        CategoryTableContract.COLUMN_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        CategoryTableContract.COLUMN_CATEGORY_NAME + " TEXT NOT NULL UNIQUE, " +
                        CategoryTableContract.COLUMN_CATEGORY_CREATED_AT + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                        ");";

        //Creates Inventory table
        String CREATE_INVENTORY_TABLE =
                "CREATE TABLE " + InventoryItemTableContract.TABLE_NAME + " (" +
                        InventoryItemTableContract.COLUMN_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        InventoryItemTableContract.COLUMN_ITEM_NAME + " TEXT NOT NULL, " +
                        InventoryItemTableContract.COLUMN_ITEM_QUANTITY + " INTEGER, " +
                        InventoryItemTableContract.COLUMN_ITEM_CREATED_AT + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        InventoryItemTableContract.COLUMN_LOW_STOCK_THRESHOLD + " INTEGER DEFAULT 5, " +
                        InventoryItemTableContract.COLUMN_CATEGORY_ID + " INTEGER, " +
                        "FOREIGN KEY (" + InventoryItemTableContract.COLUMN_CATEGORY_ID + ") REFERENCES " +
                        CategoryTableContract.TABLE_NAME + "(" +
                        CategoryTableContract.COLUMN_CATEGORY_ID +
                        ") ON DELETE SET NULL" +
                        ");";

        //Creates index so that our category based queries will be faster :)
        String CREATE_CATEGORY_INDEX =
                "CREATE INDEX idx_inventory_category ON " +
                        InventoryItemTableContract.TABLE_NAME + "(" +
                        InventoryItemTableContract.COLUMN_CATEGORY_ID +
                        ");";

        String CREATE_DEFAULT_CATEGORY = "INSERT INTO " + CategoryTableContract.TABLE_NAME +
                " (" + CategoryTableContract.COLUMN_CATEGORY_NAME + ") VALUES ('Uncategorized');";

        db.execSQL(CREATE_CATEGORY_TABLE);
        db.execSQL(CREATE_INVENTORY_TABLE);
        db.execSQL(CREATE_CATEGORY_INDEX);
        db.execSQL(CREATE_DEFAULT_CATEGORY);
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Create Category table
            db.execSQL(
                    "CREATE TABLE " + CategoryTableContract.TABLE_NAME + " (" +
                            CategoryTableContract.COLUMN_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            CategoryTableContract.COLUMN_CATEGORY_NAME + " TEXT NOT NULL UNIQUE, " +
                            CategoryTableContract.COLUMN_CATEGORY_CREATED_AT + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                            ");"
            );

            // Add category column to existing inventory table
            db.execSQL(
                    "ALTER TABLE " + InventoryItemTableContract.TABLE_NAME +
                            " ADD COLUMN " + InventoryItemTableContract.COLUMN_CATEGORY_ID + " INTEGER;"
            );

            // Create index
            db.execSQL(
                    "CREATE INDEX idx_inventory_category ON " +
                            InventoryItemTableContract.TABLE_NAME + "(" +
                            InventoryItemTableContract.COLUMN_CATEGORY_ID +
                            ");"
            );
        }
    }
    // --- Inventory Methods ---

    // Default version (uses Uncategorized = 1)
    public boolean addInventoryItem(String name, int quantity, int threshold) {
        return addInventoryItem(name, quantity, threshold, 1);
    }
    public boolean addInventoryItem(String name, int quantity, int threshold, int categoryId) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(InventoryItemTableContract.COLUMN_ITEM_NAME, name);
        values.put(InventoryItemTableContract.COLUMN_ITEM_QUANTITY, quantity);
        values.put(InventoryItemTableContract.COLUMN_LOW_STOCK_THRESHOLD, threshold);
        values.put(InventoryItemTableContract.COLUMN_ITEM_CREATED_AT, LocalDate.now().toString());
        values.put(InventoryItemTableContract.COLUMN_CATEGORY_ID, categoryId);

        long result = db.insert(InventoryItemTableContract.TABLE_NAME, null, values);
        db.close();

        return result != -1;
    }

    public boolean deleteInventoryItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(InventoryItemTableContract.TABLE_NAME, InventoryItemTableContract.COLUMN_ITEM_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }
    private InventoryItem mapCursorToInventoryItem(Cursor cursor) {
        // Inventory Fields
        int id = cursor.getInt(cursor.getColumnIndexOrThrow("item_id"));
        String name = cursor.getString(cursor.getColumnIndexOrThrow("item_name"));
        int qty = cursor.getInt(cursor.getColumnIndexOrThrow("item_qty"));
        int threshold = cursor.getInt(cursor.getColumnIndexOrThrow("item_threshold"));
        String createdAt = cursor.getString(cursor.getColumnIndexOrThrow("item_createdAt"));

        // Category fields
        int categoryId = cursor.isNull(cursor.getColumnIndexOrThrow("category_id")) ? 1 : cursor.getInt(cursor.getColumnIndexOrThrow("category_id"));
        String categoryName = cursor.isNull(cursor.getColumnIndexOrThrow("category_name")) ? "Uncategorized" : cursor.getString(cursor.getColumnIndexOrThrow("category_name"));
        String categoryCreatedAt = cursor.isNull(cursor.getColumnIndexOrThrow("category_createdAt")) ? "NOT FOUND" : cursor.getString(cursor.getColumnIndexOrThrow("category_createdAt"));

        Category category = new Category(categoryId, categoryName, categoryCreatedAt);

        return new InventoryItem(id, name, qty, createdAt, threshold, category);

    }
    public List<InventoryItem> getAllInventoryItems() {
        List<InventoryItem> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(SELECT_INVENTORY_WITH_CATEGORY, null);

        if (cursor.moveToFirst()) {
            do {
                items.add(mapCursorToInventoryItem(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return items;
    }

    public InventoryItem getInventoryItem(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = SELECT_INVENTORY_WITH_CATEGORY +
                " WHERE i." + InventoryItemTableContract.COLUMN_ITEM_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(id)});
        InventoryItem item = null;

        if (cursor.moveToFirst()) {
            item = mapCursorToInventoryItem(cursor);
        }

        cursor.close();
        db.close();
        return item;
    }

    public InventoryItem getInventoryItem(String name) {
        SQLiteDatabase db = this.getReadableDatabase();

        String query = SELECT_INVENTORY_WITH_CATEGORY +
                " WHERE i." + InventoryItemTableContract.COLUMN_ITEM_NAME + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{name});

        InventoryItem item = null;

        if (cursor.moveToFirst()) {
            item = mapCursorToInventoryItem(cursor);
        }

        cursor.close();
        db.close();
        return item;
    }

    public boolean updateInventoryItem(InventoryItem item) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(InventoryItemTableContract.COLUMN_ITEM_NAME, item.getName());
        values.put(InventoryItemTableContract.COLUMN_ITEM_QUANTITY, item.getQuantity());
        values.put(InventoryItemTableContract.COLUMN_ITEM_CREATED_AT, item.getFormattedCreatedAt());
        values.put(InventoryItemTableContract.COLUMN_LOW_STOCK_THRESHOLD, item.getLowStockThreshold());
        values.put(InventoryItemTableContract.COLUMN_CATEGORY_ID, item.getCategory().getId());

        int result = db.update(
                InventoryItemTableContract.TABLE_NAME,
                values,
                InventoryItemTableContract.COLUMN_ITEM_ID + " = ?",
                new String[]{String.valueOf(item.getId())}
        );

        db.close();

        return result > 0;
    }

    public List<InventoryItem> getItemsByCategory(long id) {
        List<InventoryItem> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = SELECT_INVENTORY_WITH_CATEGORY +
                " WHERE i." + InventoryItemTableContract.COLUMN_CATEGORY_ID + " = ?";

        Cursor cursor = db.rawQuery(query,  new String[]{String.valueOf(id)});

        if (cursor.moveToFirst()) {
            do {
                items.add(mapCursorToInventoryItem(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return items;
    }

    // --- Category Methods ---
    public boolean addCategory(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(CategoryTableContract.COLUMN_CATEGORY_NAME, name);
        values.put(CategoryTableContract.COLUMN_CATEGORY_CREATED_AT, LocalDate.now().toString());

        long result = db.insert(CategoryTableContract.TABLE_NAME, null, values);
        db.close();

        return result != -1;
    }

    public List<Category> getAllCategories() {
        List<Category> categories = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + CategoryTableContract.TABLE_NAME;
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(CategoryTableContract.COLUMN_CATEGORY_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(CategoryTableContract.COLUMN_CATEGORY_NAME));
                String createdAt = cursor.getString(cursor.getColumnIndexOrThrow(CategoryTableContract.COLUMN_CATEGORY_CREATED_AT));

                Category category = new Category(id, name, createdAt);
                categories.add(category);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return categories;
    }

    public Category getCategory(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Category category = null;

        String query = "SELECT * FROM " + CategoryTableContract.TABLE_NAME +
                " WHERE " + CategoryTableContract.COLUMN_CATEGORY_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(id)});

        if (cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(CategoryTableContract.COLUMN_CATEGORY_NAME));
            String createdAt = cursor.getString(cursor.getColumnIndexOrThrow(CategoryTableContract.COLUMN_CATEGORY_CREATED_AT));
            category = new Category(id, name, createdAt);
        }

        cursor.close();
        db.close();
        return category;
    }

    public boolean updateCategory(Category category) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(CategoryTableContract.COLUMN_CATEGORY_NAME, category.getName());
        values.put(CategoryTableContract.COLUMN_CATEGORY_CREATED_AT, category.getCreatedAt());

        int result = db.update(
                CategoryTableContract.TABLE_NAME,           // table
                values,                                     // values to update
                CategoryTableContract.COLUMN_CATEGORY_ID + " = ?", // WHERE clause
                new String[]{String.valueOf(category.getId())}     // WHERE args
        );

        db.close();
        return result > 0; // returns true if at least one row was updated
    }
}