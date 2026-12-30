package com.smartresto.personal;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etPhoneNumber;
    private EditText etOtpCode;
    private Button btnSendOtp;
    private Button btnVerifyOtp;
    private LinearLayout layoutPhone;
    private LinearLayout layoutOtp;
    private ProgressBar loadingSendOtp;
    private ProgressBar loadingVerifyOtp;
    private TextView tvResendTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        boolean isRestaurantSetupDone = prefs.getBoolean("isRestaurantSetupDone", false);

        if (isRestaurantSetupDone) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etOtpCode = findViewById(R.id.etOtpCode);
        btnSendOtp = findViewById(R.id.btnSendOtp);
        btnVerifyOtp = findViewById(R.id.btnVerifyOtp);
        layoutPhone = findViewById(R.id.layoutPhone);
        layoutOtp = findViewById(R.id.layoutOtp);
        loadingSendOtp = findViewById(R.id.loadingSendOtp);
        loadingVerifyOtp = findViewById(R.id.loadingVerifyOtp);
        tvResendTimer = findViewById(R.id.tvResendTimer);

        btnSendOtp.setOnClickListener(v -> {
            String phone = etPhoneNumber.getText() != null ? etPhoneNumber.getText().toString().trim() : "";
            if (phone.length() != 10 && !phone.isEmpty()) {
                etPhoneNumber.setError("Enter 10-digit phone number!");
                return;
            }

            loadingSendOtp.setVisibility(View.VISIBLE);
            btnSendOtp.setEnabled(false);

            v.postDelayed(() -> {
                loadingSendOtp.setVisibility(View.GONE);
                btnSendOtp.setEnabled(true);
                layoutPhone.setVisibility(View.GONE);
                layoutOtp.setVisibility(View.VISIBLE);
                tvResendTimer.setVisibility(View.VISIBLE);
                Toast.makeText(MainActivity.this, "OTP sent to +91 " + (phone.isEmpty() ? "9876543210" : phone), Toast.LENGTH_SHORT).show();
            }, 800);
        });

        btnVerifyOtp.setOnClickListener(v -> {
            String otp = etOtpCode.getText() != null ? etOtpCode.getText().toString().trim() : "";
            if (otp.length() != 6 && !otp.isEmpty()) {
                etOtpCode.setError("Enter 6-digit OTP!");
                return;
            }

            loadingVerifyOtp.setVisibility(View.VISIBLE);
            btnVerifyOtp.setEnabled(false);

            v.postDelayed(() -> {
                loadingVerifyOtp.setVisibility(View.GONE);
                btnVerifyOtp.setEnabled(true);

                String phone = etPhoneNumber.getText() != null ? etPhoneNumber.getText().toString().trim() : "";
                prefs.edit().putString("phone", phone.isEmpty() ? "9876543210" : phone).apply();

                Toast.makeText(MainActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(MainActivity.this, RoleSetupActivity.class));
                finish();
            }, 600);
        });
    }
}