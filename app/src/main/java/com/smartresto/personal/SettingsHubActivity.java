package com.smartresto.personal;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.card.MaterialCardView;

public class SettingsHubActivity extends AppCompatActivity {

    private Toolbar toolbarSettingsHub;
    private MaterialCardView cardRestaurantSettings;
    private MaterialCardView cardDeliverySettings;
    private MaterialCardView cardPrinterSettings;
    private MaterialCardView cardMenuQr;
    private MaterialCardView cardSubscription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings_hub);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();
        setupListeners();
    }

    private void initViews() {
        toolbarSettingsHub = findViewById(R.id.toolbarSettingsHub);
        cardRestaurantSettings = findViewById(R.id.cardRestaurantSettings);
        cardDeliverySettings = findViewById(R.id.cardDeliverySettings);
        cardPrinterSettings = findViewById(R.id.cardPrinterSettings);
        cardMenuQr = findViewById(R.id.cardMenuQr);
        cardSubscription = findViewById(R.id.cardSubscription);
        MaterialCardView cardBackupRestore = findViewById(R.id.cardBackupRestore);

        if (cardBackupRestore != null) {
            cardBackupRestore.setOnClickListener(v -> startActivity(new Intent(this, BackupRestoreActivity.class)));
        }
    }

    private void setupToolbar() {
        if (toolbarSettingsHub != null) {
            setSupportActionBar(toolbarSettingsHub);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Settings Hub");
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

    private void setupListeners() {
        if (cardRestaurantSettings != null) {
            cardRestaurantSettings.setOnClickListener(v -> startActivity(new Intent(this, RestoSettingsActivity.class)));
        }

        if (cardDeliverySettings != null) {
            cardDeliverySettings.setOnClickListener(v -> startActivity(new Intent(this, DeliverySettingsActivity.class)));
        }

        if (cardPrinterSettings != null) {
            cardPrinterSettings.setOnClickListener(v -> startActivity(new Intent(this, PrinterSettingsActivity.class)));
        }

        if (cardMenuQr != null) {
            cardMenuQr.setOnClickListener(v -> startActivity(new Intent(this, MenuQrActivity.class)));
        }

        if (cardSubscription != null) {
            cardSubscription.setOnClickListener(v -> startActivity(new Intent(this, SubscriptionActivity.class)));
        }
    }
}