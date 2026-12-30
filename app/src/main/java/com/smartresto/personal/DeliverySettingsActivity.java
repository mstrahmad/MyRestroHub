package com.smartresto.personal;

import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;

public class DeliverySettingsActivity extends AppCompatActivity {

    private Toolbar toolbarDeliverySettings;
    private SwitchCompat switchShopOpen;
    private EditText etMinOrderValue;
    private EditText etDeliveryFee;
    private EditText etFreeDeliveryAbove;
    private Button btnSaveDeliverySettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delivery_settings);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();
        loadSettings();
        setupListeners();
    }

    private void initViews() {
        toolbarDeliverySettings = findViewById(R.id.toolbarDeliverySettings);
        switchShopOpen = findViewById(R.id.switchShopOpen);
        etMinOrderValue = findViewById(R.id.etMinOrderValue);
        etDeliveryFee = findViewById(R.id.etDeliveryFee);
        etFreeDeliveryAbove = findViewById(R.id.etFreeDeliveryAbove);
        btnSaveDeliverySettings = findViewById(R.id.btnSaveDeliverySettings);
    }

    private void setupToolbar() {
        if (toolbarDeliverySettings != null) {
            setSupportActionBar(toolbarDeliverySettings);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Delivery Settings");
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
        if (switchShopOpen != null) switchShopOpen.setChecked(settings.isStoreOpen);
        if (etMinOrderValue != null) etMinOrderValue.setText(String.valueOf((int) settings.minOrderValue));
        if (etDeliveryFee != null) etDeliveryFee.setText(String.valueOf((int) settings.deliveryFee));
        if (etFreeDeliveryAbove != null) etFreeDeliveryAbove.setText(String.valueOf((int) settings.freeDeliveryAbove));
    }

    private void setupListeners() {
        if (btnSaveDeliverySettings != null) {
            btnSaveDeliverySettings.setOnClickListener(v -> saveSettings());
        }
    }

    private void saveSettings() {
        SettingsRepository.AppSettings settings = SettingsRepository.getInstance().getSettings(this);
        if (switchShopOpen != null) settings.isStoreOpen = switchShopOpen.isChecked();

        try {
            if (etMinOrderValue != null && etMinOrderValue.getText() != null) {
                settings.minOrderValue = Double.parseDouble(etMinOrderValue.getText().toString().trim());
            }
        } catch (Exception unused) {}

        try {
            if (etDeliveryFee != null && etDeliveryFee.getText() != null) {
                settings.deliveryFee = Double.parseDouble(etDeliveryFee.getText().toString().trim());
            }
        } catch (Exception unused) {}

        try {
            if (etFreeDeliveryAbove != null && etFreeDeliveryAbove.getText() != null) {
                settings.freeDeliveryAbove = Double.parseDouble(etFreeDeliveryAbove.getText().toString().trim());
            }
        } catch (Exception unused) {}

        SettingsRepository.getInstance().updateSettings(this, settings);
        Toast.makeText(this, "Delivery settings saved!", Toast.LENGTH_SHORT).show();
        finish();
    }
}