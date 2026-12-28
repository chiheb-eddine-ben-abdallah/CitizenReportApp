package com.example.citizenreport.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.citizenreport.model.Report;

/**
 * Data Access Object for Report CRUD operations using parameterized queries
 * and ContentValues.
 */
public class ReportDAO {
    private final DatabaseHelper dbHelper;
    private SQLiteDatabase database;

    public ReportDAO(Context context) {
        this.dbHelper = new DatabaseHelper(context.getApplicationContext());
    }

    public ReportDAO open() {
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

    public long insertReport(Report report) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_REPORT_USER_ID, report.getUserId());
        values.put(DatabaseHelper.COL_REPORT_TITLE, report.getTitle());
        values.put(DatabaseHelper.COL_REPORT_CATEGORY, report.getCategory());
        values.put(DatabaseHelper.COL_REPORT_DESCRIPTION, report.getDescription());
        values.put(DatabaseHelper.COL_REPORT_PHOTO_URI, report.getPhotoUri() == null ? "" : report.getPhotoUri());
        values.put(DatabaseHelper.COL_REPORT_LATITUDE, report.getLatitude());
        values.put(DatabaseHelper.COL_REPORT_LONGITUDE, report.getLongitude());
        values.put(DatabaseHelper.COL_REPORT_ADDRESS, report.getAddress());
        values.put(DatabaseHelper.COL_REPORT_STATUS, report.getStatus());
        values.put(DatabaseHelper.COL_REPORT_ADMIN_NOTE, report.getAdminNote() == null ? "" : report.getAdminNote());
        values.put(DatabaseHelper.COL_REPORT_CREATED_AT, report.getCreatedAt());
        return database.insert(DatabaseHelper.TABLE_REPORTS, null, values);
    }

    public int updateReportStatus(long reportId, String status, String adminNote) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_REPORT_STATUS, status);
        values.put(DatabaseHelper.COL_REPORT_ADMIN_NOTE, adminNote == null ? "" : adminNote);
        return database.update(
                DatabaseHelper.TABLE_REPORTS,
                values,
                DatabaseHelper.COL_REPORT_ID + " = ?",
                new String[]{String.valueOf(reportId)}
        );
    }

    public int deleteReport(long reportId) {
        return database.delete(
                DatabaseHelper.TABLE_REPORTS,
                DatabaseHelper.COL_REPORT_ID + " = ?",
                new String[]{String.valueOf(reportId)}
        );
    }

    public Report getReportById(long reportId) {
        String sql = "SELECT r.*, u." + DatabaseHelper.COL_USER_FULL_NAME + " AS reporter_name "
                + "FROM " + DatabaseHelper.TABLE_REPORTS + " r "
                + "LEFT JOIN " + DatabaseHelper.TABLE_USERS + " u "
                + "ON r." + DatabaseHelper.COL_REPORT_USER_ID + " = u." + DatabaseHelper.COL_USER_ID + " "
                + "WHERE r." + DatabaseHelper.COL_REPORT_ID + " = ?";
        Cursor cursor = database.rawQuery(sql, new String[]{String.valueOf(reportId)});
        Report report = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                report = cursorToReport(cursor);
            }
            cursor.close();
        }
        return report;
    }

    public Cursor fetchReportsByUserCursor(long userId) {
        return database.query(
                DatabaseHelper.TABLE_REPORTS,
                null,
                DatabaseHelper.COL_REPORT_USER_ID + " = ?",
                new String[]{String.valueOf(userId)},
                null,
                null,
                DatabaseHelper.COL_REPORT_ID + " DESC"
        );
    }

    public Cursor fetchAllReportsCursor(String statusFilter) {
        if (statusFilter == null || statusFilter.isEmpty() || "ALL".equalsIgnoreCase(statusFilter)) {
            return database.query(
                    DatabaseHelper.TABLE_REPORTS,
                    null,
                    null,
                    null,
                    null,
                    null,
                    DatabaseHelper.COL_REPORT_ID + " DESC"
            );
        }
        return database.query(
                DatabaseHelper.TABLE_REPORTS,
                null,
                DatabaseHelper.COL_REPORT_STATUS + " = ?",
                new String[]{statusFilter},
                null,
                null,
                DatabaseHelper.COL_REPORT_ID + " DESC"
        );
    }

    public int countPendingReports() {
        Cursor cursor = database.rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_REPORTS
                        + " WHERE " + DatabaseHelper.COL_REPORT_STATUS + " = ?",
                new String[]{Report.STATUS_PENDING}
        );
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    private Report cursorToReport(Cursor cursor) {
        Report report = new Report();
        report.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REPORT_ID)));
        report.setUserId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REPORT_USER_ID)));
        report.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REPORT_TITLE)));
        report.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REPORT_CATEGORY)));
        report.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REPORT_DESCRIPTION)));
        report.setPhotoUri(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REPORT_PHOTO_URI)));
        report.setLatitude(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REPORT_LATITUDE)));
        report.setLongitude(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REPORT_LONGITUDE)));
        report.setAddress(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REPORT_ADDRESS)));
        report.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REPORT_STATUS)));
        report.setAdminNote(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REPORT_ADMIN_NOTE)));
        report.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REPORT_CREATED_AT)));
        int reporterCol = cursor.getColumnIndex("reporter_name");
        if (reporterCol != -1) {
            report.setReporterName(cursor.getString(reporterCol));
        }
        return report;
    }
}
