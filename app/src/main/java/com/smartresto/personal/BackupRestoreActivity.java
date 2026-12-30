package com.smartresto.personal;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BackupRestoreActivity extends AppCompatActivity {

    private Toolbar toolbarBackupRestore;
    private Button btnExportBackup;
    private Button btnRestoreBackup;
    private TextView tvBackupInfo;

    private ActivityResultLauncher<String> createDocLauncher;
    private ActivityResultLauncher<String[]> openDocLauncher;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private boolean isProcessing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_backup_restore);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();
        setupSafLaunchers();
        setupListeners();
    }

    private void initViews() {
        toolbarBackupRestore = findViewById(R.id.toolbarBackupRestore);
        btnExportBackup = findViewById(R.id.btnExportBackup);
        btnRestoreBackup = findViewById(R.id.btnRestoreBackup);
        tvBackupInfo = findViewById(R.id.tvBackupInfo);
    }

    private void setupToolbar() {
        if (toolbarBackupRestore != null) {
            setSupportActionBar(toolbarBackupRestore);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Backup & Restore Data 💾");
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

    private void setupSafLaunchers() {
        createDocLauncher = registerForActivityResult(
                new ActivityResultContracts.CreateDocument("application/zip"),
                uri -> {
                    if (uri != null) {
                        performExportBackup(uri);
                    }
                }
        );

        openDocLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        confirmAndPerformRestore(uri);
                    }
                }
        );
    }

    private void setupListeners() {
        if (btnExportBackup != null) {
            btnExportBackup.setOnClickListener(v -> {
                if (isProcessing) return;
                String defaultFileName = "SmartResto_Backup_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) + ".zip";
                createDocLauncher.launch(defaultFileName);
            });
        }

        if (btnRestoreBackup != null) {
            btnRestoreBackup.setOnClickListener(v -> {
                if (isProcessing) return;
                openDocLauncher.launch(new String[]{"application/zip", "application/x-zip-compressed", "*/*"});
            });
        }
    }

    private void performExportBackup(Uri uri) {
        if (isProcessing) return;
        isProcessing = true;

        ProgressDialog progress = new ProgressDialog(this);
        progress.setMessage("Exporting full backup ZIP...");
        progress.setCancelable(false);
        progress.show();

        executor.execute(() -> {
            boolean success = BackupRestoreEngine.exportBackupToUri(BackupRestoreActivity.this, uri);
            runOnUiThread(() -> {
                progress.dismiss();
                isProcessing = false;
                if (success) {
                    Toast.makeText(BackupRestoreActivity.this, "Full backup exported successfully!", Toast.LENGTH_LONG).show();
                    if (tvBackupInfo != null) {
                        tvBackupInfo.setText("Last Backup Exported: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
                    }
                } else {
                    Toast.makeText(BackupRestoreActivity.this, "Backup export failed!", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void confirmAndPerformRestore(Uri uri) {
        if (isProcessing) return;
        new AlertDialog.Builder(this)
                .setTitle("Restore Full Backup ⚠️")
                .setMessage("Are you sure you want to restore this backup? All current local data will be atomically updated. Automatic safety rollback is enabled in case of error.")
                .setPositiveButton("Restore Backup", (dialog, which) -> {
                    isProcessing = true;
                    ProgressDialog progress = new ProgressDialog(BackupRestoreActivity.this);
                    progress.setMessage("Restoring full backup & validating checksums...");
                    progress.setCancelable(false);
                    progress.show();

                    executor.execute(() -> {
                        try {
                            boolean restored = BackupRestoreEngine.restoreBackupFromUri(BackupRestoreActivity.this, uri);
                            runOnUiThread(() -> {
                                progress.dismiss();
                                isProcessing = false;
                                if (restored) {
                                    Toast.makeText(BackupRestoreActivity.this, "Full backup restored successfully! App data refreshed.", Toast.LENGTH_LONG).show();
                                    finish();
                                }
                            });
                        } catch (Exception e) {
                            runOnUiThread(() -> {
                                progress.dismiss();
                                isProcessing = false;
                                new AlertDialog.Builder(BackupRestoreActivity.this)
                                        .setTitle("Restore Failed")
                                        .setMessage("Validation error: " + e.getMessage() + "\nExisting application data was automatically preserved.")
                                        .setPositiveButton("OK", null)
                                        .show();
                            });
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}