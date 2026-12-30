package com.smartresto.personal;

import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class RestoSettingsActivity extends AppCompatActivity {

    private Toolbar toolbarSettings;
    private EditText etShopName;
    private EditText etAddress;
    private EditText etPhone;
    private EditText etUpi;
    private EditText etTagline;
    private EditText etGstNo;
    private EditText etFooterMessage;
    private Button btnSaveSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resto_settings);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();
        loadSettings();
        setupListeners();
    }

    private void initViews() {
        toolbarSettings = findViewById(R.id.toolbarSettings);
        etShopName = findViewById(R.id.etShopName);
        etAddress = findViewById(R.id.etAddress);
        etPhone = findViewById(R.id.etPhone);
        etUpi = findViewById(R.id.etUpi);
        etTagline = findViewById(R.id.etTagline);
        etGstNo = findViewById(R.id.etGstNo);
        etFooterMessage = findViewById(R.id.etFooterMessage);
        btnSaveSettings = findViewById(R.id.btnSaveSettings);
    }

    private void setupToolbar() {
        if (toolbarSettings != null) {
            setSupportActionBar(toolbarSettings);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Restaurant Settings ⚙️");
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadSettings() {
        SettingsRepository.AppSettings settings = SettingsRepository.getInstance().getSettings(this);
        if (etShopName != null) etShopName.setText(settings.shopName);
        if (etAddress != null) etAddress.setText(settings.address);
        if (etPhone != null) etPhone.setText(settings.phone);
        if (etUpi != null) etUpi.setText(settings.upiId);
        if (etTagline != null) etTagline.setText(settings.tagline);
        if (etGstNo != null) etGstNo.setText(settings.gstNo);
        if (etFooterMessage != null) etFooterMessage.setText(settings.footerMessage);
    }

    private void setupListeners() {
        if (btnSaveSettings != null) {
            btnSaveSettings.setOnClickListener(v -> saveSettings());
        }
    }

    private void saveSettings() {
        SettingsRepository.AppSettings settings = SettingsRepository.getInstance().getSettings(this);

        if (etShopName != null && etShopName.getText() != null) settings.shopName = etShopName.getText().toString().trim();
        if (etAddress != null && etAddress.getText() != null) settings.address = etAddress.getText().toString().trim();
        if (etPhone != null && etPhone.getText() != null) settings.phone = etPhone.getText().toString().trim();
        if (etUpi != null && etUpi.getText() != null) settings.upiId = etUpi.getText().toString().trim();
        if (etTagline != null && etTagline.getText() != null) settings.tagline = etTagline.getText().toString().trim();
        if (etGstNo != null && etGstNo.getText() != null) settings.gstNo = etGstNo.getText().toString().trim();
        if (etFooterMessage != null && etFooterMessage.getText() != null) settings.footerMessage = etFooterMessage.getText().toString().trim();

        SettingsRepository.getInstance().updateSettings(this, settings);
        Toast.makeText(this, "Restaurant settings saved!", Toast.LENGTH_SHORT).show();
        finish();
    }
}