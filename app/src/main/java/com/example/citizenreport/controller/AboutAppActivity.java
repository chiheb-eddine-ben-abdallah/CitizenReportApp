package com.example.citizenreport.controller;

import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.citizenreport.R;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

/**
 * Programmatic (Java-only) Activity without an XML layout file.
 * Reads res/raw/user_manual.txt and builds the entire view hierarchy in Java.
 */
public class AboutAppActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int padMd = getResources().getDimensionPixelSize(R.dimen.spacing_md);
        int padLg = getResources().getDimensionPixelSize(R.dimen.spacing_lg);
        int logoSize = getResources().getDimensionPixelSize(R.dimen.logo_size);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        scrollView.setBackgroundColor(ContextCompat.getColor(this, R.color.color_background));

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(padLg, padLg, padLg, padLg);
        container.setGravity(Gravity.CENTER_HORIZONTAL);

        ImageView ivLogo = new ImageView(this);
        LinearLayout.LayoutParams logoParams = new LinearLayout.LayoutParams(logoSize, logoSize);
        logoParams.bottomMargin = padMd;
        ivLogo.setLayoutParams(logoParams);
        ivLogo.setImageResource(R.drawable.ic_report_logo);
        ivLogo.setContentDescription(getString(R.string.app_name));
        container.addView(ivLogo);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(getString(R.string.about_title));
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_title));
        tvTitle.setTypeface(null, Typeface.BOLD);
        tvTitle.setTextColor(ContextCompat.getColor(this, R.color.color_text_primary));
        container.addView(tvTitle);

        TextView tvSubtitle = new TextView(this);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        subParams.bottomMargin = padMd;
        tvSubtitle.setLayoutParams(subParams);
        tvSubtitle.setText(getString(R.string.about_subtitle));
        tvSubtitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_caption));
        tvSubtitle.setTextColor(ContextCompat.getColor(this, R.color.color_text_secondary));
        container.addView(tvSubtitle);

        TextView tvManual = new TextView(this);
        LinearLayout.LayoutParams manualParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        manualParams.bottomMargin = padLg;
        tvManual.setLayoutParams(manualParams);
        tvManual.setPadding(padMd, padMd, padMd, padMd);
        tvManual.setBackgroundColor(ContextCompat.getColor(this, R.color.color_surface));
        tvManual.setTextColor(ContextCompat.getColor(this, R.color.color_text_primary));
        tvManual.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.text_body));
        tvManual.setText(readRawManual());
        container.addView(tvManual);

        Button btnBack = new Button(this);
        btnBack.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        btnBack.setText(getString(R.string.btn_back));
        btnBack.setBackgroundColor(ContextCompat.getColor(this, R.color.color_primary));
        btnBack.setTextColor(ContextCompat.getColor(this, R.color.color_white));
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        container.addView(btnBack);

        scrollView.addView(container);
        setContentView(scrollView);
    }

    private String readRawManual() {
        StringBuilder sb = new StringBuilder();
        try (InputStream is = getResources().openRawResource(R.raw.user_manual);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
        } catch (IOException ignored) {
        }
        return sb.toString();
    }
}
