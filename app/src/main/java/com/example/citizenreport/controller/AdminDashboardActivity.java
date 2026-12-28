package com.example.citizenreport.controller;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.citizenreport.R;
import com.example.citizenreport.adapter.ReportCursorAdapter;
import com.example.citizenreport.db.ReportDAO;
import com.example.citizenreport.model.Report;
import com.example.citizenreport.utils.SessionManager;

/**
 * Administrator dashboard listing all citizen reports with status filtering.
 */
public class AdminDashboardActivity extends AppCompatActivity {

    private static final int REQ_ADMIN_DETAIL = 401;

    private SessionManager sessionManager;
    private ReportDAO reportDAO;
    private ReportCursorAdapter adapter;
    private ListView lvReports;
    private TextView tvEmpty;
    private Spinner spStatusFilter;

    private final String[] filterValues = new String[]{
            "ALL",
            Report.STATUS_PENDING,
            Report.STATUS_IN_PROGRESS,
            Report.STATUS_RESOLVED,
            Report.STATUS_REJECTED
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        sessionManager = new SessionManager(this);
        reportDAO = new ReportDAO(this);

        lvReports = findViewById(R.id.lvAdminReports);
        tvEmpty = findViewById(R.id.tvAdminEmpty);
        spStatusFilter = findViewById(R.id.spAdminStatusFilter);
        Button btnLogout = findViewById(R.id.btnAdminLogout);

        String[] filterLabels = new String[]{
                getString(R.string.status_all),
                getString(R.string.status_pending),
                getString(R.string.status_in_progress),
                getString(R.string.status_resolved),
                getString(R.string.status_rejected)
        };
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, filterLabels);
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStatusFilter.setAdapter(filterAdapter);

        spStatusFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadReports(filterValues[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        lvReports.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(AdminDashboardActivity.this, ReportDetailActivity.class);
                intent.putExtra(ReportDetailActivity.EXTRA_REPORT_ID, id);
                intent.putExtra(ReportDetailActivity.EXTRA_IS_ADMIN, true);
                startActivityForResult(intent, REQ_ADMIN_DETAIL);
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sessionManager.clearSession();
                startActivity(new Intent(AdminDashboardActivity.this, LoginActivity.class));
                finish();
            }
        });

        loadReports("ALL");
    }

    private void loadReports(String statusFilter) {
        reportDAO.open();
        Cursor cursor = reportDAO.fetchAllReportsCursor(statusFilter);
        if (adapter == null) {
            adapter = new ReportCursorAdapter(this, cursor);
            lvReports.setAdapter(adapter);
        } else {
            adapter.changeCursor(cursor);
        }
        boolean isEmpty = cursor == null || cursor.getCount() == 0;
        tvEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_ADMIN_DETAIL && resultCode == RESULT_OK) {
            int pos = spStatusFilter.getSelectedItemPosition();
            loadReports(filterValues[pos >= 0 ? pos : 0]);
            if (data != null && data.hasExtra(CitizenHomeActivity.EXTRA_RESULT_MSG)) {
                Toast.makeText(this, data.getStringExtra(CitizenHomeActivity.EXTRA_RESULT_MSG), Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (adapter != null && adapter.getCursor() != null) {
            adapter.getCursor().close();
        }
        reportDAO.close();
    }
}
