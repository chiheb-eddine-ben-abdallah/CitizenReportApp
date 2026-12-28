package com.example.citizenreport.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.citizenreport.model.User;

/**
 * Data Access Object for User CRUD and authentication queries.
 */
public class UserDAO {
    private final DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    public UserDAO(Context context) {
        this.dbHelper = new DatabaseHelper(context.getApplicationContext());
    }

    public UserDAO open() {
        if (database == null || !database.isOpen()) {
            database = dbHelper.getWritableDatabase();
        }
        return this;
    }

    public void close() {
        if (database != null && database.isOpen()) {
            database.close();
        }
        dbHelper.close();
    }

    public long insertUser(User user) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_USER_FULL_NAME, user.getFullName());
        values.put(DatabaseHelper.COL_USER_EMAIL, user.getEmail().trim().toLowerCase());
        values.put(DatabaseHelper.COL_USER_PASSWORD, user.getPassword());
        values.put(DatabaseHelper.COL_USER_ROLE, user.getRole());
        values.put(DatabaseHelper.COL_USER_PHONE, user.getPhone());
        return database.insert(DatabaseHelper.TABLE_USERS, null, values);
    }

    public boolean emailExists(String email) {
        String normalized = email.trim().toLowerCase();
        Cursor cursor = database.query(
                DatabaseHelper.TABLE_USERS,
                new String[]{DatabaseHelper.COL_USER_ID},
                DatabaseHelper.COL_USER_EMAIL + " = ?",
                new String[]{normalized},
                null, null, null
        );
        boolean exists = cursor != null && cursor.moveToFirst();
        if (cursor != null) {
            cursor.close();
        }
        return exists;
    }

    public User authenticate(String email, String password) {
        String normalized = email.trim().toLowerCase();
        Cursor cursor = database.query(
                DatabaseHelper.TABLE_USERS,
                null,
                DatabaseHelper.COL_USER_EMAIL + " = ? AND " + DatabaseHelper.COL_USER_PASSWORD + " = ?",
                new String[]{normalized, password},
                null, null, null
        );
        User user = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                user = cursorToUser(cursor);
            }
            cursor.close();
        }
        return user;
    }

    public User getUserById(long id) {
        Cursor cursor = database.query(
                DatabaseHelper.TABLE_USERS,
                null,
                DatabaseHelper.COL_USER_ID + " = ?",
                new String[]{String.valueOf(id)},
                null, null, null
        );
        User user = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                user = cursorToUser(cursor);
            }
            cursor.close();
        }
        return user;
    }

    public Cursor fetchAllUsersCursor() {
        return database.query(
                DatabaseHelper.TABLE_USERS,
                null,
                null,
                null,
                null,
                null,
                DatabaseHelper.COL_USER_FULL_NAME + " ASC"
        );
    }

    private User cursorToUser(Cursor cursor) {
        User user = new User();
        user.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID)));
        user.setFullName(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_FULL_NAME)));
        user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_EMAIL)));
        user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_PASSWORD)));
        user.setRole(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ROLE)));
        user.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_PHONE)));
        return user;
    }
}
