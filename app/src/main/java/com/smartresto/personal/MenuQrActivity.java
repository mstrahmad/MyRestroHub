package com.smartresto.personal;

import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.List;
import java.util.Locale;

public class MenuQrActivity extends AppCompatActivity {

    private Toolbar toolbarMenuQr;
    private TextView tvQrShopName;
    private Button btnShareQr;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_qr);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();
        loadRestaurantInfo();
        setupListeners();
    }

    private void initViews() {
        toolbarMenuQr = findViewById(R.id.toolbarMenuQr);
        tvQrShopName = findViewById(R.id.tvQrShopName);
        btnShareQr = findViewById(R.id.btnShareQr);
    }

    private void setupToolbar() {
        if (toolbarMenuQr != null) {
            setSupportActionBar(toolbarMenuQr);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Digital Menu QR Standee");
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

    private void loadRestaurantInfo() {
        SettingsRepository.AppSettings settings = SettingsRepository.getInstance().getSettings(this);
        if (tvQrShopName != null) tvQrShopName.setText(settings.shopName.toUpperCase(Locale.ROOT));
    }

    private void setupListeners() {
        if (btnShareQr != null) {
            btnShareQr.setOnClickListener(v -> shareMenuQrPdf());
        }
    }

    private void shareMenuQrPdf() {
        SettingsRepository.AppSettings settings = SettingsRepository.getInstance().getSettings(this);
        List<MockRepository.RestoItem> menuItems = MenuRepository.getInstance().getAllItems(this);

        StringBuilder sb = new StringBuilder();
        sb.append("=======================================\n");
        sb.append("       ").append(settings.shopName.toUpperCase(Locale.ROOT)).append("\n");
        sb.append("       DIGITAL MENU QR STANDEE\n");
        sb.append("=======================================\n\n");
        sb.append("Scan QR at Table 1 for Instant Self-Ordering!\n\n");
        sb.append("CURRENT DIGITAL MENU:\n");
        for (MockRepository.RestoItem item : menuItems) {
            sb.append("• ").append(item.name).append(" [").append(item.category).append("] — ₹ ").append((int) item.price).append("\n");
        }
        sb.append("\n=======================================\n");
        sb.append("Powered by SmartResto Offline Engine\n");

        PdfReportGenerator.generateAndSharePdf(this, "MENU_QR_STANDEE", sb.toString());
    }
}