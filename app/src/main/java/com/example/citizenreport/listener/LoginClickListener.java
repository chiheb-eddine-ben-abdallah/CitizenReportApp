package com.example.citizenreport.listener;

import android.view.View;

import com.example.citizenreport.controller.LoginActivity;

/**
 * Explicit named View.OnClickListener class handling Login button clicks.
 */
public class LoginClickListener implements View.OnClickListener {

    private final LoginActivity activity;

    public LoginClickListener(LoginActivity activity) {
        this.activity = activity;
    }

    @Override
    public void onClick(View v) {
        activity.attemptLogin();
    }
}
