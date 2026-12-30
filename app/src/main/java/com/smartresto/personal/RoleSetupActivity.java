package com.smartresto.personal;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class RoleSetupActivity extends AppCompatActivity {

    private TextInputEditText etSetupName;
    private MaterialButton btnStartApp;
    private MaterialButton btnRoleStaff;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_setup);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#F8F9FA"));
        if (getWindow().getDecorView() != null) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        etSetupName = findViewById(R.id.etSetupName);
        btnStartApp = findViewById(R.id.btnStartApp);
        btnRoleStaff = findViewById(R.id.btnRoleStaff);

        SharedPreferences prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        SharedPreferences constants = getSharedPreferences("AppConstants", Context.MODE_PRIVATE);

        btnStartApp.setOnClickListener(v -> {
            String restoName = etSetupName.getText() != null ? etSetupName.getText().toString().trim() : "";
            if (restoName.isEmpty()) {
                restoName = "Smart Restaurant";
            }

            prefs.edit()
                    .putBoolean("isRestaurantSetupDone", true)
                    .putString("restaurant_name", restoName)
                    .apply();

            constants.edit()
                    .putString("role", "master")
                    .putString("shop_name", restoName)
                    .apply();

            Toast.makeText(this, "Setup Complete! Welcome to " + restoName, Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
        });

        btnRoleStaff.setOnClickListener(v -> {
            prefs.edit()
                    .putBoolean("isRestaurantSetupDone", true)
                    .putString("restaurant_name", "Staff Mode")
                    .apply();

            constants.edit()
                    .putString("role", "staff")
                    .apply();

            Toast.makeText(this, "Logged in as Staff", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
        });
    }
}