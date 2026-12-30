package com.smartresto.personal;

import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class PrinterSettingsActivity extends AppCompatActivity {

    private Toolbar toolbarPrinter;
    private TextView tvConnectedPrinterName;
    private TextView tvConnectedPrinterMac;
    private MaterialButton btnTestPrint;
    private CheckBox cbShowGstin;
    private CheckBox cbShowFssai;
    private CheckBox cbShowQrCode;
    private CheckBox cbShowFooter;
    private MaterialButton btnSavePrinterSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_printer_settings);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();
        loadSettings();
        setupListeners();
    }

    private void initViews() {
        toolbarPrinter = findViewById(R.id.toolbarPrinter);
        tvConnectedPrinterName = findViewById(R.id.tvConnectedPrinterName);
        tvConnectedPrinterMac = findViewById(R.id.tvConnectedPrinterMac);
        btnTestPrint = findViewById(R.id.btnTestPrint);
        cbShowGstin = findViewById(R.id.cbShowGstin);
        cbShowFssai = findViewById(R.id.cbShowFssai);
        cbShowQrCode = findViewById(R.id.cbShowQrCode);
        cbShowFooter = findViewById(R.id.cbShowFooter);
        btnSavePrinterSettings = findViewById(R.id.btnSavePrinterSettings);
    }

    private void setupToolbar() {
        if (toolbarPrinter != null) {
            setSupportActionBar(toolbarPrinter);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Printer Settings 🖨️");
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
        if (tvConnectedPrinterName != null) tvConnectedPrinterName.setText(settings.printerName);
        if (tvConnectedPrinterMac != null) tvConnectedPrinterMac.setText("MAC: " + settings.printerMac);
        if (cbShowGstin != null) cbShowGstin.setChecked(settings.showGstinOnBill);
        if (cbShowFssai != null) cbShowFssai.setChecked(settings.showFssaiOnBill);
        if (cbShowQrCode != null) cbShowQrCode.setChecked(settings.showQrOnBill);
        if (cbShowFooter != null) cbShowFooter.setChecked(settings.showFooterOnBill);
    }

    private void setupListeners() {
        if (btnTestPrint != null) {
            btnTestPrint.setOnClickListener(v -> performTestPrint());
        }

        if (btnSavePrinterSettings != null) {
            btnSavePrinterSettings.setOnClickListener(v -> saveSettings());
        }
    }

    private void performTestPrint() {
        SettingsRepository.AppSettings settings = SettingsRepository.getInstance().getSettings(this);
        StringBuilder sb = new StringBuilder();
        sb.append("---------------------------------------\n");
        sb.append("       ").append(settings.shopName.toUpperCase(Locale.ROOT)).append("\n");
        sb.append("       ").append(settings.tagline).append("\n");
        sb.append("---------------------------------------\n");
        sb.append("TEST RECEIPT PRINT\n");
        sb.append("Date: ").append(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new java.util.Date())).append("\n");
        sb.append("Status: Local Thermal Engine OK\n");
        if (settings.showGstinOnBill) sb.append("GSTIN: ").append(settings.gstNo).append("\n");
        if (settings.showFssaiOnBill) sb.append("FSSAI: ").append(settings.fssaiNo).append("\n");
        sb.append("---------------------------------------\n");
        sb.append("• Paneer Butter Masala  x1  ₹ 280.00\n");
        sb.append("• Butter Naan           x2  ₹  80.00\n");
        sb.append("---------------------------------------\n");
        sb.append("Grand Total: ₹ 360.00\n");
        sb.append("---------------------------------------\n");
        if (settings.showFooterOnBill) sb.append(settings.footerMessage).append("\n");

        PdfReportGenerator.generateAndSharePdf(this, "TEST_PRINT_RECEIPT", sb.toString());
    }

    private void saveSettings() {
        SettingsRepository.AppSettings settings = SettingsRepository.getInstance().getSettings(this);
        if (cbShowGstin != null) settings.showGstinOnBill = cbShowGstin.isChecked();
        if (cbShowFssai != null) settings.showFssaiOnBill = cbShowFssai.isChecked();
        if (cbShowQrCode != null) settings.showQrOnBill = cbShowQrCode.isChecked();
        if (cbShowFooter != null) settings.showFooterOnBill = cbShowFooter.isChecked();

        SettingsRepository.getInstance().updateSettings(this, settings);
        Toast.makeText(this, "Printer settings saved!", Toast.LENGTH_SHORT).show();
        finish();
    }
}