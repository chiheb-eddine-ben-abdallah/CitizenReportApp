package com.example.citizenreport.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.citizenreport.model.Report;
import com.example.citizenreport.model.User;

/**
 * SQLiteOpenHelper managing schema creation, upgrades, and initial seed data
 * for citizen_report.db.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "citizen_report.db";
    public static final int DATABASE_VERSION = 1;

    // Users table
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "_id";
    public static final String COL_USER_FULL_NAME = "full_name";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PASSWORD = "password";
    public static final String COL_USER_ROLE = "role";
    public static final String COL_USER_PHONE = "phone";

    // Reports table
    public static final String TABLE_REPORTS = "reports";
    public static final String COL_REPORT_ID = "_id";
    public static final String COL_REPORT_USER_ID = "user_id";
    public static final String COL_REPORT_TITLE = "title";
    public static final String COL_REPORT_CATEGORY = "category";
    public static final String COL_REPORT_DESCRIPTION = "description";
    public static final String COL_REPORT_PHOTO_URI = "photo_uri";
    public static final String COL_REPORT_LATITUDE = "latitude";
    public static final String COL_REPORT_LONGITUDE = "longitude";
    public static final String COL_REPORT_ADDRESS = "address";
    public static final String COL_REPORT_STATUS = "status";
    public static final String COL_REPORT_ADMIN_NOTE = "admin_note";
    public static final String COL_REPORT_CREATED_AT = "created_at";

    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + " ("
                    + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_USER_FULL_NAME + " TEXT NOT NULL, "
                    + COL_USER_EMAIL + " TEXT NOT NULL UNIQUE, "
                    + COL_USER_PASSWORD + " TEXT NOT NULL, "
                    + COL_USER_ROLE + " TEXT NOT NULL, "
                    + COL_USER_PHONE + " TEXT"
                    + ");";

    private static final String CREATE_TABLE_REPORTS =
            "CREATE TABLE " + TABLE_REPORTS + " ("
                    + COL_REPORT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_REPORT_USER_ID + " INTEGER NOT NULL, "
                    + COL_REPORT_TITLE + " TEXT NOT NULL, "
                    + COL_REPORT_CATEGORY + " TEXT NOT NULL, "
                    + COL_REPORT_DESCRIPTION + " TEXT NOT NULL, "
                    + COL_REPORT_PHOTO_URI + " TEXT, "
                    + COL_REPORT_LATITUDE + " REAL DEFAULT 0.0, "
                    + COL_REPORT_LONGITUDE + " REAL DEFAULT 0.0, "
                    + COL_REPORT_ADDRESS + " TEXT NOT NULL, "
                    + COL_REPORT_STATUS + " TEXT NOT NULL, "
                    + COL_REPORT_ADMIN_NOTE + " TEXT, "
                    + COL_REPORT_CREATED_AT + " TEXT NOT NULL, "
                    + "FOREIGN KEY(" + COL_REPORT_USER_ID + ") REFERENCES "
                    + TABLE_USERS + "(" + COL_USER_ID + ") ON DELETE CASCADE"
                    + ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_REPORTS);
        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REPORTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        // Seed 1 Admin user
        ContentValues adminValues = new ContentValues();
        adminValues.put(COL_USER_FULL_NAME, "Municipal Admin");
        adminValues.put(COL_USER_EMAIL, "admin@city.gov");
        adminValues.put(COL_USER_PASSWORD, "admin123");
        adminValues.put(COL_USER_ROLE, User.ROLE_ADMIN);
        adminValues.put(COL_USER_PHONE, "+15550100");
        db.insert(TABLE_USERS, null, adminValues);

        // Seed 1 Citizen user
        ContentValues citizenValues = new ContentValues();
        citizenValues.put(COL_USER_FULL_NAME, "Alice Martin");
        citizenValues.put(COL_USER_EMAIL, "citizen@city.gov");
        citizenValues.put(COL_USER_PASSWORD, "citizen123");
        citizenValues.put(COL_USER_ROLE, User.ROLE_CITIZEN);
        citizenValues.put(COL_USER_PHONE, "+15550199");
        long citizenId = db.insert(TABLE_USERS, null, citizenValues);

        // Seed 3 sample reports in different statuses
        insertSampleReport(db, citizenId,
                "Deep Pothole on Main St",
                "Road Damage",
                "Large pothole near the crosswalk causing traffic hazard for cyclists and cars.",
                48.8566, 2.3522,
                "42 Main Street, Downtown",
                Report.STATUS_PENDING,
                "",
                "2026-12-26 09:30");

        insertSampleReport(db, citizenId,
                "Broken Streetlight at Oak Park",
                "Streetlight",
                "Lamp post #14 has been flickering and completely dark since Tuesday night.",
                48.8584, 2.2945,
                "15 Oak Park Avenue",
                Report.STATUS_IN_PROGRESS,
                "Electrical crew dispatched for inspection.",
                "2026-12-27 14:15");

        insertSampleReport(db, citizenId,
                "Overflowing Recycling Bin",
                "Garbage",
                "Public recycling container at Central Plaza is full and spilling onto sidewalk.",
                48.8606, 2.3376,
                "Central Plaza North",
                Report.STATUS_RESOLVED,
                "Sanitation team cleared and sanitized the area.",
                "2026-12-28 08:05");
    }

    private void insertSampleReport(SQLiteDatabase db, long userId, String title, String category,
                                    String description, double lat, double lng, String address,
                                    String status, String adminNote, String createdAt) {
        ContentValues values = new ContentValues();
        values.put(COL_REPORT_USER_ID, userId);
        values.put(COL_REPORT_TITLE, title);
        values.put(COL_REPORT_CATEGORY, category);
        values.put(COL_REPORT_DESCRIPTION, description);
        values.put(COL_REPORT_PHOTO_URI, "");
        values.put(COL_REPORT_LATITUDE, lat);
        values.put(COL_REPORT_LONGITUDE, lng);
        values.put(COL_REPORT_ADDRESS, address);
        values.put(COL_REPORT_STATUS, status);
        values.put(COL_REPORT_ADMIN_NOTE, adminNote);
        values.put(COL_REPORT_CREATED_AT, createdAt);
        db.insert(TABLE_REPORTS, null, values);
    }
}
