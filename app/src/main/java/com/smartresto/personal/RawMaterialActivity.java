package com.smartresto.personal;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.List;
import java.util.Locale;

public class RawMaterialActivity extends AppCompatActivity implements InventoryRepository.OnInventoryChangeListener {

    private Toolbar toolbarRawMaterial;
    private LinearLayout llRawMaterialsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_raw_material);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();

        InventoryRepository.getInstance().registerListener(this);
        refreshData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        InventoryRepository.getInstance().unregisterListener(this);
    }

    @Override
    public void onInventoryChanged() {
        runOnUiThread(this::refreshData);
    }

    private void initViews() {
        toolbarRawMaterial = findViewById(R.id.toolbarRawMaterial);
        llRawMaterialsList = findViewById(R.id.llRawMaterialsList);
    }

    private void setupToolbar() {
        if (toolbarRawMaterial != null) {
            setSupportActionBar(toolbarRawMaterial);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Raw Materials Stock");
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

    private void refreshData() {
        if (llRawMaterialsList == null) return;
        llRawMaterialsList.removeAllViews();

        List<InventoryRepository.RawMaterialItem> list = InventoryRepository.getInstance().getAllMaterials(this);
        LayoutInflater inflater = LayoutInflater.from(this);

        for (InventoryRepository.RawMaterialItem mat : list) {
            View card = inflater.inflate(R.layout.item_raw_material, llRawMaterialsList, false);
            TextView tvName = card.findViewById(R.id.tvMaterialName);
            TextView tvCategory = card.findViewById(R.id.tvMaterialCategory);
            TextView tvStock = card.findViewById(R.id.tvMaterialStock);
            TextView tvStatus = card.findViewById(R.id.tvMaterialStatus);

            if (tvName != null) tvName.setText(mat.name);
            if (tvCategory != null) tvCategory.setText(mat.category + " • Rate: ₹" + (int) mat.costPerUnit + "/" + mat.unit);
            if (tvStock != null) tvStock.setText(String.format(Locale.getDefault(), "%.1f %s", mat.quantity, mat.unit));

            if (tvStatus != null) {
                if (mat.isLowStock()) {
                    tvStatus.setText("Low Stock");
                    tvStatus.setTextColor(Color.parseColor("#991b1b"));
                    tvStatus.setBackgroundColor(Color.parseColor("#fee2e2"));
                } else {
                    tvStatus.setText("In Stock");
                    tvStatus.setTextColor(Color.parseColor("#166534"));
                    tvStatus.setBackgroundColor(Color.parseColor("#dcfce7"));
                }
            }

            card.setOnClickListener(v ->
                Toast.makeText(this, mat.name + " Current Stock: " + mat.quantity + " " + mat.unit, Toast.LENGTH_SHORT).show()
            );

            llRawMaterialsList.addView(card);
        }
    }
}