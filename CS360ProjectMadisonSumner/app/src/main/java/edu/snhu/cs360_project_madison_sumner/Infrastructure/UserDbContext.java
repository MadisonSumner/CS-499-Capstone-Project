package edu.snhu.cs360_project_madison_sumner.Infrastructure;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
public class UserDbContext extends SQLiteOpenHelper {
    public UserDbContext(Context context) {
        super(
                context,
                DatabaseSchema.USER_DATABASE_NAME,
                null,
                DatabaseSchema.DATABASE_VERSION
        );
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create user table - Only needs to be in User Context
        String CREATE_USERS_TABLE = "CREATE TABLE " + UserTableContract.TABLE_USERS + " (" +
                UserTableContract.COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                UserTableContract.COLUMN_USERNAME + " TEXT UNIQUE, " +
                UserTableContract.COLUMN_PASSWORD + " TEXT)";
        db.execSQL(CREATE_USERS_TABLE);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + UserTableContract.TABLE_USERS);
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
}
