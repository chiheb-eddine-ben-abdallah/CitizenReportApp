package com.example.citizenreport.adapter;

import android.content.Context;
import android.database.Cursor;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.cursoradapter.widget.SimpleCursorAdapter;

import com.example.citizenreport.R;
import com.example.citizenreport.db.DatabaseHelper;
import com.example.citizenreport.model.Report;

/**
 * SimpleCursorAdapter subclass binding SQLite report rows into item_report.xml
 * with color-coded status badges.
 */
public class ReportCursorAdapter extends SimpleCursorAdapter {

    private static final String[] FROM_COLUMNS = new String[]{
            DatabaseHelper.COL_REPORT_TITLE,
            DatabaseHelper.COL_REPORT_CATEGORY,
            DatabaseHelper.COL_REPORT_ADDRESS,
            DatabaseHelper.COL_REPORT_CREATED_AT,
            DatabaseHelper.COL_REPORT_STATUS
    };

    private static final int[] TO_VIEWS = new int[]{
            R.id.tvItemTitle,
            R.id.tvItemCategory,
            R.id.tvItemAddress,
            R.id.tvItemDate,
            R.id.tvItemStatus
    };

    public ReportCursorAdapter(Context context, Cursor cursor) {
        super(context, R.layout.item_report, cursor, FROM_COLUMNS, TO_VIEWS, 0);
    }

    @Override
    public void bindView(View view, Context context, Cursor cursor) {
        super.bindView(view, context, cursor);

        TextView tvStatus = view.findViewById(R.id.tvItemStatus);
        String status = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REPORT_STATUS));

        int colorRes;
        String displayStatus;
        if (Report.STATUS_IN_PROGRESS.equals(status)) {
            colorRes = R.color.status_in_progress;
            displayStatus = context.getResources().getString(R.string.status_in_progress);
        } else if (Report.STATUS_RESOLVED.equals(status)) {
            colorRes = R.color.status_resolved;
            displayStatus = context.getResources().getString(R.string.status_resolved);
        } else if (Report.STATUS_REJECTED.equals(status)) {
            colorRes = R.color.status_rejected;
            displayStatus = context.getResources().getString(R.string.status_rejected);
        } else {
            colorRes = R.color.status_pending;
            displayStatus = context.getResources().getString(R.string.status_pending);
        }

        tvStatus.setText(displayStatus);
        if (tvStatus.getBackground() instanceof GradientDrawable) {
            ((GradientDrawable) tvStatus.getBackground().mutate())
                    .setColor(ContextCompat.getColor(context, colorRes));
        } else {
            tvStatus.setBackgroundColor(ContextCompat.getColor(context, colorRes));
        }
    }
}
