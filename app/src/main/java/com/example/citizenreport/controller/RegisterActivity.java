package com.example.citizenreport.controller;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.citizenreport.R;
import com.example.citizenreport.db.UserDAO;
import com.example.citizenreport.model.User;

/**
 * Activity allowing new citizens to register an account in SQLite.
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName;
    private EditText etEmail;
    private EditText etPhone;
    private EditText etPassword;
    private UserDAO userDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        userDAO = new UserDAO(this);
        etFullName = findViewById(R.id.etRegFullName);
        etEmail = findViewById(R.id.etRegEmail);
        etPhone = findViewById(R.id.etRegPhone);
        etPassword = findViewById(R.id.etRegPassword);
        Button btnRegisterSubmit = findViewById(R.id.btnRegisterSubmit);

        btnRegisterSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registerCitizen();
            }
        });
    }

    private void registerCitizen() {
        String fullName = etFullName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(fullName) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, getString(R.string.err_empty_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        userDAO.open();
        if (userDAO.emailExists(email)) {
            userDAO.close();
            Toast.makeText(this, getString(R.string.err_email_exists), Toast.LENGTH_SHORT).show();
            return;
        }

        User newUser = new User(fullName, email, password, User.ROLE_CITIZEN, phone);
        long id = userDAO.insertUser(newUser);
        userDAO.close();

        if (id > 0) {
            Toast.makeText(this, getString(R.string.msg_register_success), Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
