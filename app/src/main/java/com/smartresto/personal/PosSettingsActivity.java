package com.smartresto.personal;

import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;

public class PosSettingsActivity extends AppCompatActivity {

    private Toolbar toolbarPosSettings;
    private SwitchCompat switchOnlineOrders;
    private SwitchCompat switchTableWorkflow;
    private SwitchCompat switchSplitPayments;
    private Button btnSavePosSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pos_settings);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();
        setupListeners();
    }

    private void initViews() {
        toolbarPosSettings = findViewById(R.id.toolbarPosSettings);
        switchOnlineOrders = findViewById(R.id.switchOnlineOrders);
        switchTableWorkflow = findViewById(R.id.switchTableWorkflow);
        switchSplitPayments = findViewById(R.id.switchSplitPayments);
        btnSavePosSettings = findViewById(R.id.btnSavePosSettings);
    }

    private void setupToolbar() {
        if (toolbarPosSettings != null) {
            setSupportActionBar(toolbarPosSettings);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("POS Settings");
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
        if (btnSavePosSettings != null) {
            btnSavePosSettings.setOnClickListener(v -> {
                Toast.makeText(this, "POS Workflow Settings saved!", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }
}