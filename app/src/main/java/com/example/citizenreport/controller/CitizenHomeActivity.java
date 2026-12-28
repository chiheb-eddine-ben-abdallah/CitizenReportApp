package com.example.citizenreport.controller;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.citizenreport.R;
import com.example.citizenreport.adapter.ReportCursorAdapter;
import com.example.citizenreport.db.ReportDAO;
import com.example.citizenreport.service.StatusSyncService;
import com.example.citizenreport.utils.SessionManager;

/**
 * Citizen dashboard displaying their submitted reports and status tracking.
 * Uses startActivityForResult / onActivityResult for responsive explicit intents.
 */
public class CitizenHomeActivity extends AppCompatActivity {

    public static final int REQ_CREATE_REPORT = 201;
    public static final int REQ_VIEW_REPORT = 202;
    public static final String EXTRA_RESULT_MSG = "extra_result_msg";

    private SessionManager sessionManager;
    private ReportDAO reportDAO;
    private ReportCursorAdapter adapter;
    private ListView lvReports;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_citizen_home);

        sessionManager = new SessionManager(this);
        reportDAO = new ReportDAO(this);

        TextView tvWelcome = findViewById(R.id.tvCitizenWelcome);
        tvWelcome.setText(getString(R.string.citizen_home_title));

        lvReports = findViewById(R.id.lvCitizenReports);
        tvEmpty = findViewById(R.id.tvCitizenEmpty);

        Button btnNewReport = findViewById(R.id.btnNewReport);
        Button btnAbout = findViewById(R.id.btnCitizenAbout);
        Button btnLogout = findViewById(R.id.btnCitizenLogout);

        btnNewReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CitizenHomeActivity.this, CreateReportActivity.class);
                startActivityForResult(intent, REQ_CREATE_REPORT);
            }
        });

        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(CitizenHomeActivity.this, AboutAppActivity.class));
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sessionManager.clearSession();
                startActivity(new Intent(CitizenHomeActivity.this, LoginActivity.class));
                finish();
            }
        });

        lvReports.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(CitizenHomeActivity.this, ReportDetailActivity.class);
                intent.putExtra(ReportDetailActivity.EXTRA_REPORT_ID, id);
                intent.putExtra(ReportDetailActivity.EXTRA_IS_ADMIN, false);
                startActivityForResult(intent, REQ_VIEW_REPORT);
            }
        });

        loadCitizenReports();
        startService(new Intent(this, StatusSyncService.class));
    }

    private void loadCitizenReports() {
        reportDAO.open();
        Cursor cursor = reportDAO.fetchReportsByUserCursor(sessionManager.getUserId());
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
        if (resultCode == RESULT_OK) {
            loadCitizenReports();
            if (data != null && data.hasExtra(EXTRA_RESULT_MSG)) {
                Toast.makeText(this, data.getStringExtra(EXTRA_RESULT_MSG), Toast.LENGTH_SHORT).show();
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
