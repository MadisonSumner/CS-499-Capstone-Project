package edu.snhu.cs360_project_madison_sumner.Infrastructure;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import edu.snhu.cs360_project_madison_sumner.Domain.InventoryItem;

public class InventoryDbContext extends SQLiteOpenHelper {
    public InventoryDbContext(Context context) {
        super(
                context,
                DatabaseSchema.DATABASE_NAME,
                null,
                DatabaseSchema.DATABASE_VERSION
        );
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create user table
        String CREATE_USERS_TABLE = "CREATE TABLE " + UserTableContract.TABLE_USERS + " (" +
                UserTableContract.COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                UserTableContract.COLUMN_USERNAME + " TEXT UNIQUE, " +
                UserTableContract.COLUMN_PASSWORD + " TEXT)";
        db.execSQL(CREATE_USERS_TABLE);

        // Create inventory table
        String CREATE_INVENTORY_TABLE = "CREATE TABLE " + InventoryItemTableContract.TABLE_ITEMS + " (" +
                InventoryItemTableContract.COLUMN_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                InventoryItemTableContract.COLUMN_ITEM_NAME + " TEXT, " +
                InventoryItemTableContract.COLUMN_ITEM_QUANTITY + " INTEGER, " +
                InventoryItemTableContract.COLUMN_ITEM_CREATED_AT + " TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(CREATE_INVENTORY_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop old table if it exists
        db.execSQL("DROP TABLE IF EXISTS " + UserTableContract.TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + InventoryItemTableContract.TABLE_ITEMS);
        onCreate(db);
    }

    public boolean insertNewUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(UserTableContract.COLUMN_USERNAME, username);
        values.put(UserTableContract.COLUMN_PASSWORD, password);

        long result = db.insert(UserTableContract.TABLE_USERS, null, values);
        db.close();

        return result != -1; // returns true if insert succeeded
    }

    public boolean HasUsernameAndPassword(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + UserTableContract.TABLE_USERS +
                        " WHERE " + UserTableContract.COLUMN_USERNAME + "=? AND " + UserTableContract.COLUMN_PASSWORD + "=?",
                new String[]{username, password});

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    // --- Inventory Methods ---
    public boolean addInventoryItem(String name, int quantity) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(InventoryItemTableContract.COLUMN_ITEM_NAME, name);
        values.put(InventoryItemTableContract.COLUMN_ITEM_QUANTITY, quantity);
        values.put(InventoryItemTableContract.COLUMN_ITEM_CREATED_AT, LocalDate.now().toString());

        long result = db.insert(InventoryItemTableContract.TABLE_ITEMS, null, values);
        db.close();

        return result != -1;
    }

    public boolean deleteInventoryItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(InventoryItemTableContract.TABLE_ITEMS, InventoryItemTableContract.COLUMN_ITEM_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }
    public List<InventoryItem> getAllInventoryItems(){
        List<InventoryItem> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + InventoryItemTableContract.TABLE_ITEMS, null);

        if(cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(InventoryItemTableContract.COLUMN_ITEM_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(InventoryItemTableContract.COLUMN_ITEM_NAME));
                int qty = cursor.getInt(cursor.getColumnIndexOrThrow(InventoryItemTableContract.COLUMN_ITEM_QUANTITY));
                String createdAt = cursor.getString(cursor.getColumnIndexOrThrow(InventoryItemTableContract.COLUMN_ITEM_CREATED_AT));

                InventoryItem item = new InventoryItem(id, name, qty, createdAt);
                items.add(item);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return items;
    }

    public InventoryItem getInventoryItem(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        InventoryItem item = null;

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + InventoryItemTableContract.TABLE_ITEMS + " WHERE " + InventoryItemTableContract.COLUMN_ITEM_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        if (cursor != null && cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(InventoryItemTableContract.COLUMN_ITEM_NAME));
            int qty = cursor.getInt(cursor.getColumnIndexOrThrow(InventoryItemTableContract.COLUMN_ITEM_QUANTITY));
            String createdAt = cursor.getString(cursor.getColumnIndexOrThrow(InventoryItemTableContract.COLUMN_ITEM_CREATED_AT));

            item = new InventoryItem(id, name, qty, createdAt);
        }

        if (cursor != null) cursor.close();
        db.close();

        return item;
    }

    public InventoryItem getInventoryItem(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        InventoryItem item = null;

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + InventoryItemTableContract.TABLE_ITEMS + " WHERE " + InventoryItemTableContract.COLUMN_ITEM_NAME + " = ?",
                new String[]{String.valueOf(name)}
        );

        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow(InventoryItemTableContract.COLUMN_ITEM_ID));
            int qty = cursor.getInt(cursor.getColumnIndexOrThrow(InventoryItemTableContract.COLUMN_ITEM_QUANTITY));
            String createdAt = cursor.getString(cursor.getColumnIndexOrThrow(InventoryItemTableContract.COLUMN_ITEM_CREATED_AT));

            item = new InventoryItem(id, name, qty, createdAt);
        }

        if (cursor != null) cursor.close();
        db.close();

        return item;
    }

    public boolean updateInventoryItem(InventoryItem item) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(InventoryItemTableContract.COLUMN_ITEM_NAME, item.getName());
        values.put(InventoryItemTableContract.COLUMN_ITEM_QUANTITY, item.getQuantity());
        values.put(InventoryItemTableContract.COLUMN_ITEM_CREATED_AT, item.getFormattedCreatedAt());

        int result = db.update(
                InventoryItemTableContract.TABLE_ITEMS,
                values,
                InventoryItemTableContract.COLUMN_ITEM_ID + " = ?",
                new String[]{String.valueOf(item.getId())}
        );

        db.close();

        return result > 0;
    }
}