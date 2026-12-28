package com.example.citizenreport.service;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

import com.example.citizenreport.db.ReportDAO;

/**
 * Lightweight background service checking pending reports count.
 */
public class StatusSyncService extends Service {
    private static final String TAG = "StatusSyncService";

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                ReportDAO reportDAO = new ReportDAO(StatusSyncService.this);
                reportDAO.open();
                int pendingCount = reportDAO.countPendingReports();
                reportDAO.close();
                Log.d(TAG, "Synced pending reports count: " + pendingCount);
                stopSelf(startId);
            }
        }).start();
        return START_NOT_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
