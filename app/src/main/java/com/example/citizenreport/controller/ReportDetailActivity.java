package com.example.citizenreport.controller;

import android.Manifest;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.citizenreport.R;
import com.example.citizenreport.db.ReportDAO;
import com.example.citizenreport.model.Report;
import com.example.citizenreport.utils.NotificationHelper;

/**
 * Displays full details of a report, supports Implicit Intents (Map, Share, Call),
 * and exposes Admin status update / delete actions.
 */
public class ReportDetailActivity extends AppCompatActivity {

    public static final String EXTRA_REPORT_ID = "extra_report_id";
    public static final String EXTRA_IS_ADMIN = "extra_is_admin";
    private static final int REQ_CALL_PHONE = 501;

    private ReportDAO reportDAO;
    private NotificationHelper notificationHelper;
    private Report report;
    private boolean isAdmin;

    private Spinner spUpdateStatus;
    private EditText etAdminNote;

    private final String[] statusValues = new String[]{
            Report.STATUS_PENDING,
            Report.STATUS_IN_PROGRESS,
            Report.STATUS_RESOLVED,
            Report.STATUS_REJECTED
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_detail);

        long reportId = getIntent().getLongExtra(EXTRA_REPORT_ID, -1);
        isAdmin = getIntent().getBooleanExtra(EXTRA_IS_ADMIN, false);

        reportDAO = new ReportDAO(this);
        notificationHelper = new NotificationHelper(this);

        reportDAO.open();
        report = reportDAO.getReportById(reportId);
        reportDAO.close();

        if (report == null) {
            finish();
            return;
        }

        bindReportDetails();
        setupImplicitActionButtons();
        setupAdminControls();
    }

    private void bindReportDetails() {
        ImageView ivPhoto = findViewById(R.id.ivDetailPhoto);
        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvCategory = findViewById(R.id.tvDetailCategory);
        TextView tvStatus = findViewById(R.id.tvDetailStatus);
        TextView tvReporter = findViewById(R.id.tvDetailReporter);
        TextView tvDate = findViewById(R.id.tvDetailDate);
        TextView tvLocation = findViewById(R.id.tvDetailLocation);
        TextView tvDescription = findViewById(R.id.tvDetailDescription);
        TextView tvAdminNote = findViewById(R.id.tvDetailAdminNote);

        if (!TextUtils.isEmpty(report.getPhotoUri())) {
            ivPhoto.setImageURI(Uri.parse(report.getPhotoUri()));
        }
        tvTitle.setText(report.getTitle());
        tvCategory.setText(report.getCategory());
        tvReporter.setText(getString(
                R.string.label_reported_by,
                TextUtils.isEmpty(report.getReporterName()) ? "-" : report.getReporterName()
        ));
        tvDate.setText(getString(R.string.label_date, report.getCreatedAt()));
        tvLocation.setText(getString(R.string.label_location, report.getAddress()));
        tvDescription.setText(report.getDescription());
        tvAdminNote.setText(TextUtils.isEmpty(report.getAdminNote())
                ? getString(R.string.label_no_admin_note)
                : report.getAdminNote());

        applyStatusBadge(tvStatus, report.getStatus());
    }

    private void applyStatusBadge(TextView tvStatus, String status) {
        int colorRes = R.color.status_pending;
        String label = getString(R.string.status_pending);
        if (Report.STATUS_IN_PROGRESS.equals(status)) {
            colorRes = R.color.status_in_progress;
            label = getString(R.string.status_in_progress);
        } else if (Report.STATUS_RESOLVED.equals(status)) {
            colorRes = R.color.status_resolved;
            label = getString(R.string.status_resolved);
        } else if (Report.STATUS_REJECTED.equals(status)) {
            colorRes = R.color.status_rejected;
            label = getString(R.string.status_rejected);
        }
        tvStatus.setText(label);
        if (tvStatus.getBackground() instanceof GradientDrawable) {
            ((GradientDrawable) tvStatus.getBackground().mutate())
                    .setColor(ContextCompat.getColor(this, colorRes));
        }
    }

    private void setupImplicitActionButtons() {
        Button btnViewMap = findViewById(R.id.btnViewMap);
        Button btnShare = findViewById(R.id.btnShareReport);
        Button btnCall = findViewById(R.id.btnCallMunicipality);

        btnViewMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openLocationOnMap();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareReportSummary();
            }
        });

        btnCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                callMunicipality();
            }
        });
    }

    private void openLocationOnMap() {
        String label = Uri.encode(report.getTitle());
        Uri geoUri;
        if (report.getLatitude() != 0.0 || report.getLongitude() != 0.0) {
            geoUri = Uri.parse("geo:" + report.getLatitude() + "," + report.getLongitude()
                    + "?q=" + report.getLatitude() + "," + report.getLongitude() + "(" + label + ")");
        } else {
            geoUri = Uri.parse("geo:0,0?q=" + Uri.encode(report.getAddress()));
        }
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, geoUri);
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Toast.makeText(this, getString(R.string.msg_no_app_available), Toast.LENGTH_SHORT).show();
        }
    }

    private void shareReportSummary() {
        String summary = getString(
                R.string.share_template,
                report.getTitle(),
                report.getCategory(),
                report.getStatus(),
                report.getAddress(),
                report.getDescription()
        );
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, report.getTitle());
        shareIntent.putExtra(Intent.EXTRA_TEXT, summary);
        if (shareIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(Intent.createChooser(shareIntent, getString(R.string.share_chooser_title)));
        } else {
            Toast.makeText(this, getString(R.string.msg_no_app_available), Toast.LENGTH_SHORT).show();
        }
    }

    private void callMunicipality() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this, new String[]{Manifest.permission.CALL_PHONE}, REQ_CALL_PHONE);
            return;
        }
        launchCallIntent(Intent.ACTION_CALL);
    }

    private void launchCallIntent(String action) {
        Uri telUri = Uri.parse("tel:" + getString(R.string.municipal_hotline_number));
        Intent callIntent = new Intent(action, telUri);
        if (callIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(callIntent);
        } else {
            Toast.makeText(this, getString(R.string.msg_no_app_available), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupAdminControls() {
        LinearLayout layoutAdmin = findViewById(R.id.layoutAdminActions);
        if (!isAdmin) {
            layoutAdmin.setVisibility(View.GONE);
            return;
        }
        layoutAdmin.setVisibility(View.VISIBLE);

        spUpdateStatus = findViewById(R.id.spUpdateStatus);
        etAdminNote = findViewById(R.id.etAdminNote);
        Button btnUpdateStatus = findViewById(R.id.btnUpdateStatus);
        Button btnDeleteReport = findViewById(R.id.btnDeleteReport);

        String[] statusLabels = new String[]{
                getString(R.string.status_pending),
                getString(R.string.status_in_progress),
                getString(R.string.status_resolved),
                getString(R.string.status_rejected)
        };
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, statusLabels);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spUpdateStatus.setAdapter(statusAdapter);

        for (int i = 0; i < statusValues.length; i++) {
            if (statusValues[i].equals(report.getStatus())) {
                spUpdateStatus.setSelection(i);
                break;
            }
        }
        etAdminNote.setText(report.getAdminNote());

        btnUpdateStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateReportStatus();
            }
        });

        btnDeleteReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmDeleteReport();
            }
        });
    }

    private void updateReportStatus() {
        int selectedIndex = spUpdateStatus.getSelectedItemPosition();
        String newStatus = statusValues[selectedIndex >= 0 ? selectedIndex : 0];
        String note = etAdminNote.getText().toString().trim();

        reportDAO.open();
        int rows = reportDAO.updateReportStatus(report.getId(), newStatus, note);
        reportDAO.close();

        if (rows > 0) {
            notificationHelper.notifyStatusUpdated(report.getId(), report.getTitle(), newStatus);
            Intent result = new Intent();
            result.putExtra(CitizenHomeActivity.EXTRA_RESULT_MSG, getString(R.string.msg_report_updated_result));
            setResult(RESULT_OK, result);
            finish();
        }
    }

    private void confirmDeleteReport() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_delete_title))
                .setMessage(getString(R.string.dialog_delete_message))
                .setPositiveButton(getString(R.string.dialog_confirm), new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        reportDAO.open();
                        int rows = reportDAO.deleteReport(report.getId());
                        reportDAO.close();
                        if (rows > 0) {
                            Intent result = new Intent();
                            result.putExtra(
                                    CitizenHomeActivity.EXTRA_RESULT_MSG,
                                    getString(R.string.msg_report_deleted_result)
                            );
                            setResult(RESULT_OK, result);
                            finish();
                        }
                    }
                })
                .setNegativeButton(getString(R.string.dialog_cancel), null)
                .show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CALL_PHONE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                launchCallIntent(Intent.ACTION_CALL);
            } else {
                // Graceful fallback to dialer if CALL_PHONE permission is denied
                launchCallIntent(Intent.ACTION_DIAL);
            }
        }
    }
}
