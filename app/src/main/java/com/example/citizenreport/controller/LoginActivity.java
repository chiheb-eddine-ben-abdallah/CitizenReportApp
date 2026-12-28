package com.example.citizenreport.controller;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.citizenreport.R;
import com.example.citizenreport.db.UserDAO;
import com.example.citizenreport.listener.LoginClickListener;
import com.example.citizenreport.model.User;
import com.example.citizenreport.utils.SessionManager;

/**
 * Launcher Activity handling user authentication.
 * Demonstrates Explicit Named Listener, Anonymous Listener, and Implicit XML Listener.
 */
public class LoginActivity extends AppCompatActivity {

    private static final int REQ_POST_NOTIFICATIONS = 101;

    private EditText etEmail;
    private EditText etPassword;
    private UserDAO userDAO;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            navigateToDashboard(sessionManager.isAdmin());
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        userDAO = new UserDAO(this);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnGoRegister = findViewById(R.id.btnGoRegister);

        // 1. Explicit (Named) Listener class
        btnLogin.setOnClickListener(new LoginClickListener(this));

        // 2. Anonymous Listener class
        btnGoRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });

        requestNotificationPermissionIfNeeded();
    }

    /**
     * 3. Implicit XML Listener wired via android:onClick="onAboutClicked".
     */
    public void onAboutClicked(View view) {
        Intent intent = new Intent(this, AboutAppActivity.class);
        startActivity(intent);
    }

    public void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, getString(R.string.err_empty_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        userDAO.open();
        User user = userDAO.authenticate(email, password);
        userDAO.close();

        if (user == null) {
            Toast.makeText(this, getString(R.string.err_invalid_credentials), Toast.LENGTH_SHORT).show();
            return;
        }

        sessionManager.createSession(user);
        Toast.makeText(this, getString(R.string.msg_welcome_user, user.getFullName()), Toast.LENGTH_SHORT).show();
        navigateToDashboard(user.isAdmin());
        finish();
    }

    private void navigateToDashboard(boolean isAdmin) {
        Intent intent = isAdmin
                ? new Intent(this, AdminDashboardActivity.class)
                : new Intent(this, CitizenHomeActivity.class);
        startActivity(intent);
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQ_POST_NOTIFICATIONS
                );
            }
        }
    }
}
