package com.example.citizenreport.controller;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.citizenreport.R;
import com.example.citizenreport.db.ReportDAO;
import com.example.citizenreport.model.Report;
import com.example.citizenreport.utils.NotificationHelper;
import com.example.citizenreport.utils.SessionManager;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Activity for submitting a new civic report with photo (Camera/Gallery)
 * and GPS/manual location.
 */
public class CreateReportActivity extends AppCompatActivity {

    private static final int REQ_CAMERA_PERMISSION = 301;
    private static final int REQ_LOCATION_PERMISSION = 302;
    private static final int REQ_IMAGE_CAPTURE = 303;
    private static final int REQ_IMAGE_PICK = 304;

    private EditText etTitle;
    private Spinner spCategory;
    private EditText etDescription;
    private ImageView ivPreview;
    private TextView tvCoordinates;
    private EditText etAddress;

    private Uri selectedPhotoUri;
    private double currentLat = 0.0;
    private double currentLng = 0.0;

    private SessionManager sessionManager;
    private ReportDAO reportDAO;
    private NotificationHelper notificationHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_report);

        sessionManager = new SessionManager(this);
        reportDAO = new ReportDAO(this);
        notificationHelper = new NotificationHelper(this);

        etTitle = findViewById(R.id.etReportTitle);
        spCategory = findViewById(R.id.spCategory);
        etDescription = findViewById(R.id.etReportDescription);
        ivPreview = findViewById(R.id.ivReportPhotoPreview);
        tvCoordinates = findViewById(R.id.tvCoordinates);
        etAddress = findViewById(R.id.etAddress);

        Button btnTakePhoto = findViewById(R.id.btnTakePhoto);
        Button btnPickGallery = findViewById(R.id.btnPickGallery);
        Button btnGetLocation = findViewById(R.id.btnGetLocation);
        Button btnSubmit = findViewById(R.id.btnSubmitReport);

        String[] categories = new String[]{
                getString(R.string.cat_road),
                getString(R.string.cat_streetlight),
                getString(R.string.cat_garbage),
                getString(R.string.cat_water),
                getString(R.string.cat_other)
        };
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(catAdapter);

        btnTakePhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkCameraPermissionAndCapture();
            }
        });

        btnPickGallery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGalleryPicker();
            }
        });

        btnGetLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkLocationPermissionAndFetch();
            }
        });

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitReport();
            }
        });
    }

    private void checkCameraPermissionAndCapture() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this, new String[]{Manifest.permission.CAMERA}, REQ_CAMERA_PERMISSION);
        } else {
            launchCameraIntent();
        }
    }

    private void launchCameraIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ignored) {
            }
            if (photoFile != null) {
                selectedPhotoUri = FileProvider.getUriForFile(
                        this,
                        getPackageName() + ".fileprovider",
                        photoFile
                );
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, selectedPhotoUri);
                startActivityForResult(takePictureIntent, REQ_IMAGE_CAPTURE);
            }
        } else {
            Toast.makeText(this, getString(R.string.msg_no_app_available), Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile("REPORT_" + timeStamp + "_", ".jpg", storageDir);
    }

    private void openGalleryPicker() {
        Intent pickIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        if (pickIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(pickIntent, REQ_IMAGE_PICK);
        } else {
            Toast.makeText(this, getString(R.string.msg_no_app_available), Toast.LENGTH_SHORT).show();
        }
    }

    private void checkLocationPermissionAndFetch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    REQ_LOCATION_PERMISSION
            );
        } else {
            fetchLastKnownLocation();
        }
    }

    private void fetchLastKnownLocation() {
        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (locationManager == null) {
            Toast.makeText(this, getString(R.string.msg_location_unavailable), Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (location == null) {
                location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            }
            if (location != null) {
                currentLat = location.getLatitude();
                currentLng = location.getLongitude();
                tvCoordinates.setText(getString(R.string.label_coordinates, currentLat, currentLng));
                if (TextUtils.isEmpty(etAddress.getText().toString().trim())) {
                    etAddress.setText(String.format(Locale.US, "%.5f, %.5f", currentLat, currentLng));
                }
                Toast.makeText(this, getString(R.string.msg_location_captured), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, getString(R.string.msg_location_unavailable), Toast.LENGTH_SHORT).show();
            }
        } catch (SecurityException e) {
            Toast.makeText(this, getString(R.string.msg_permission_denied), Toast.LENGTH_SHORT).show();
        }
    }

    private void submitReport() {
        String title = etTitle.getText().toString().trim();
        String category = spCategory.getSelectedItem().toString();
        String description = etDescription.getText().toString().trim();
        String address = etAddress.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(description) || TextUtils.isEmpty(address)) {
            Toast.makeText(this, getString(R.string.err_empty_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
        Report report = new Report();
        report.setUserId(sessionManager.getUserId());
        report.setTitle(title);
        report.setCategory(category);
        report.setDescription(description);
        report.setPhotoUri(selectedPhotoUri != null ? selectedPhotoUri.toString() : "");
        report.setLatitude(currentLat);
        report.setLongitude(currentLng);
        report.setAddress(address);
        report.setStatus(Report.STATUS_PENDING);
        report.setAdminNote("");
        report.setCreatedAt(now);

        reportDAO.open();
        long reportId = reportDAO.insertReport(report);
        reportDAO.close();

        if (reportId > 0) {
            notificationHelper.notifyReportSubmitted(reportId, title);
            Intent result = new Intent();
            result.putExtra(CitizenHomeActivity.EXTRA_RESULT_MSG, getString(R.string.msg_report_created_result));
            setResult(RESULT_OK, result);
            finish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK) {
            return;
        }
        if (requestCode == REQ_IMAGE_CAPTURE && selectedPhotoUri != null) {
            ivPreview.setImageURI(selectedPhotoUri);
        } else if (requestCode == REQ_IMAGE_PICK && data != null && data.getData() != null) {
            selectedPhotoUri = data.getData();
            ivPreview.setImageURI(selectedPhotoUri);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (grantResults.length == 0 || grantResults[0] != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, getString(R.string.msg_permission_denied), Toast.LENGTH_SHORT).show();
            return;
        }
        if (requestCode == REQ_CAMERA_PERMISSION) {
            launchCameraIntent();
        } else if (requestCode == REQ_LOCATION_PERMISSION) {
            fetchLastKnownLocation();
        }
    }
}
