package com.example.citizenreport.utils;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.citizenreport.R;
import com.example.citizenreport.controller.ReportDetailActivity;

/**
 * Helper class for creating notification channels and dispatching local notifications
 * when reports are submitted or updated.
 */
public class NotificationHelper {
    public static final String CHANNEL_ID = "citizen_report_updates";
    private static final int NOTIFICATION_ID_SUBMIT = 1001;
    private static final int NOTIFICATION_ID_STATUS = 1002;

    private final Context context;

    public NotificationHelper(Context context) {
        this.context = context.getApplicationContext();
        createNotificationChannel();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = context.getResources().getString(R.string.notif_channel_name);
            String description = context.getResources().getString(R.string.notif_channel_desc);
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public void notifyReportSubmitted(long reportId, String reportTitle) {
        String title = context.getResources().getString(R.string.notif_submitted_title);
        String body = context.getResources().getString(R.string.notif_submitted_body, reportTitle);
        showNotification(NOTIFICATION_ID_SUBMIT, reportId, title, body, false);
    }

    public void notifyStatusUpdated(long reportId, String reportTitle, String newStatus) {
        String title = context.getResources().getString(R.string.notif_status_title);
        String body = context.getResources().getString(R.string.notif_status_body, reportTitle, newStatus);
        showNotification(NOTIFICATION_ID_STATUS, reportId, title, body, true);
    }

    private void showNotification(int notificationId, long reportId, String title, String body, boolean isAdmin) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }

        Intent intent = new Intent(context, ReportDetailActivity.class);
        intent.putExtra(ReportDetailActivity.EXTRA_REPORT_ID, reportId);
        intent.putExtra(ReportDetailActivity.EXTRA_IS_ADMIN, isAdmin);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent pendingIntent = PendingIntent.getActivity(context, (int) reportId, intent, flags);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_report_logo)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat.from(context).notify(notificationId + (int) reportId, builder.build());
    }
}
