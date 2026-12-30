package com.smartresto.personal;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class StaffFormActivity extends AppCompatActivity {

    private TextView tvWorkerFormTitle;
    private TextView tvWorkerCode;
    private EditText etWorkerName;
    private EditText etWorkerPhone;
    private EditText etAltPhone;
    private EditText etWorkerAddress;
    private EditText etDesignation;
    private Spinner spinnerSalaryType;
    private EditText etDailyRate;
    private EditText etMonthlySalary;
    private androidx.appcompat.widget.SwitchCompat switchWorkerActive;
    private MaterialButton btnSaveWorker;
    private MaterialButton btnDeleteWorker;

    private String editingStaffId = null;
    private StaffRepository.StaffMember existingStaff = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_form);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        editingStaffId = getIntent().getStringExtra("STAFF_ID");

        initViews();
        setupSpinner();
        loadDataIfEditing();
        setupListeners();
    }

    private void initViews() {
        tvWorkerFormTitle = findViewById(R.id.tvWorkerFormTitle);
        tvWorkerCode = findViewById(R.id.tvWorkerCode);
        etWorkerName = findViewById(R.id.etWorkerName);
        etWorkerPhone = findViewById(R.id.etWorkerPhone);
        etAltPhone = findViewById(R.id.etAltPhone);
        etWorkerAddress = findViewById(R.id.etWorkerAddress);
        etDesignation = findViewById(R.id.etDesignation);
        spinnerSalaryType = findViewById(R.id.spinnerSalaryType);
        etDailyRate = findViewById(R.id.etDailyRate);
        etMonthlySalary = findViewById(R.id.etMonthlySalary);
        switchWorkerActive = findViewById(R.id.switchWorkerActive);
        btnSaveWorker = findViewById(R.id.btnSaveWorker);
        btnDeleteWorker = findViewById(R.id.btnDeleteWorker);
    }

    private void setupSpinner() {
        if (spinnerSalaryType != null) {
            String[] salaryTypes = new String[]{"Daily", "Monthly", "Hourly"};
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, salaryTypes);
            spinnerSalaryType.setAdapter(adapter);
        }
    }

    private void loadDataIfEditing() {
        if (editingStaffId != null && !editingStaffId.isEmpty()) {
            existingStaff = StaffRepository.getInstance().getStaffById(this, editingStaffId);
            if (existingStaff != null) {
                tvWorkerFormTitle.setText("Edit Worker");
                tvWorkerCode.setText("ID: " + existingStaff.id);
                etWorkerName.setText(existingStaff.name);
                etWorkerPhone.setText(existingStaff.phone);
                etAltPhone.setText(existingStaff.altPhone);
                etWorkerAddress.setText(existingStaff.address);
                etDesignation.setText(existingStaff.designation);
                etDailyRate.setText(String.valueOf((int) existingStaff.dailyRate));
                etMonthlySalary.setText(String.valueOf((int) existingStaff.monthlySalary));
                switchWorkerActive.setChecked(existingStaff.isActive);

                if (btnDeleteWorker != null) {
                    btnDeleteWorker.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    private void setupListeners() {
        if (btnSaveWorker != null) {
            btnSaveWorker.setOnClickListener(v -> saveStaff());
        }

        if (btnDeleteWorker != null) {
            btnDeleteWorker.setOnClickListener(v -> {
                if (existingStaff != null) {
                    new AlertDialog.Builder(this)
                            .setTitle("Delete Staff Member")
                            .setMessage("Are you sure you want to delete '" + existingStaff.name + "'?")
                            .setPositiveButton("Delete", (dialog, which) -> {
                                StaffRepository.getInstance().deleteStaffMember(this, existingStaff.id);
                                Toast.makeText(this, "Staff member deleted", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                }
            });
        }
    }

    private void saveStaff() {
        String name = etWorkerName.getText() != null ? etWorkerName.getText().toString().trim() : "";
        String phone = etWorkerPhone.getText() != null ? etWorkerPhone.getText().toString().trim() : "";
        String altPhone = etAltPhone.getText() != null ? etAltPhone.getText().toString().trim() : "";
        String address = etWorkerAddress.getText() != null ? etWorkerAddress.getText().toString().trim() : "";
        String designation = etDesignation.getText() != null ? etDesignation.getText().toString().trim() : "Waiter";
        String dailyStr = etDailyRate.getText() != null ? etDailyRate.getText().toString().trim() : "500";
        String monthlyStr = etMonthlySalary.getText() != null ? etMonthlySalary.getText().toString().trim() : "15000";

        if (name.isEmpty()) {
            etWorkerName.setError("Staff name required!");
            return;
        }

        double dailyRate = 500.0;
        double monthlySalary = 15000.0;
        try { dailyRate = Double.parseDouble(dailyStr); } catch (Exception unused) {}
        try { monthlySalary = Double.parseDouble(monthlyStr); } catch (Exception unused) {}

        boolean isActive = switchWorkerActive != null && switchWorkerActive.isChecked();

        if (existingStaff != null) {
            existingStaff.name = name;
            existingStaff.phone = phone;
            existingStaff.altPhone = altPhone;
            existingStaff.address = address;
            existingStaff.designation = designation;
            existingStaff.dailyRate = dailyRate;
            existingStaff.monthlySalary = monthlySalary;
            existingStaff.isActive = isActive;

            StaffRepository.getInstance().updateStaffMember(this, existingStaff);
            Toast.makeText(this, "Staff updated!", Toast.LENGTH_SHORT).show();
        } else {
            StaffRepository.StaffMember newStaff = new StaffRepository.StaffMember(null, name, phone, designation, dailyRate);
            newStaff.altPhone = altPhone;
            newStaff.address = address;
            newStaff.monthlySalary = monthlySalary;
            newStaff.isActive = isActive;

            StaffRepository.getInstance().addStaffMember(this, newStaff);
            Toast.makeText(this, "Staff added!", Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}