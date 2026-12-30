package com.smartresto.personal;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.List;
import java.util.Locale;

public class InventorySettingsActivity extends AppCompatActivity implements InventoryRepository.OnInventoryChangeListener {

    private Toolbar toolbarInventory;
    private MaterialCardView btnOpenPurchaseEntry;
    private MaterialCardView btnLowStockAlerts;
    private TextView tvLowStockCountText;
    private LinearLayout materialsContainer;
    private ExtendedFloatingActionButton fabAddMaterial;

    private boolean filterLowStockOnly = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_settings);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();
        setupListeners();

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
        toolbarInventory = findViewById(R.id.toolbarInventory);
        btnOpenPurchaseEntry = findViewById(R.id.btnOpenPurchaseEntry);
        btnLowStockAlerts = findViewById(R.id.btnLowStockAlerts);
        tvLowStockCountText = findViewById(R.id.tvLowStockCountText);
        materialsContainer = findViewById(R.id.materialsContainer);
        fabAddMaterial = findViewById(R.id.fabAddMaterial);
    }

    private void setupToolbar() {
        if (toolbarInventory != null) {
            setSupportActionBar(toolbarInventory);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Inventory & Stock");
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
        if (btnOpenPurchaseEntry != null) {
            btnOpenPurchaseEntry.setOnClickListener(v -> startActivity(new Intent(this, PurchaseEntryActivity.class)));
        }

        if (btnLowStockAlerts != null) {
            btnLowStockAlerts.setOnClickListener(v -> {
                filterLowStockOnly = !filterLowStockOnly;
                Toast.makeText(this, filterLowStockOnly ? "Showing Low Stock Items" : "Showing All Items", Toast.LENGTH_SHORT).show();
                refreshData();
            });
        }

        if (fabAddMaterial != null) {
            fabAddMaterial.setOnClickListener(v -> showAddMaterialDialog());
        }
    }

    private void refreshData() {
        if (materialsContainer == null) return;
        materialsContainer.removeAllViews();

        List<InventoryRepository.RawMaterialItem> list = InventoryRepository.getInstance().getAllMaterials(this);
        LayoutInflater inflater = LayoutInflater.from(this);

        int lowStockCount = 0;
        for (InventoryRepository.RawMaterialItem mat : list) {
            if (mat.isLowStock()) lowStockCount++;
        }

        if (tvLowStockCountText != null) {
            tvLowStockCountText.setText("Low Stock: " + lowStockCount + " items");
        }

        for (InventoryRepository.RawMaterialItem mat : list) {
            if (filterLowStockOnly && !mat.isLowStock()) {
                continue;
            }

            View card = inflater.inflate(R.layout.item_raw_material, materialsContainer, false);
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

            card.setOnClickListener(v -> showStockAdjustmentDialog(mat));

            card.setOnLongClickListener(v -> {
                showMaterialOptionsDialog(mat);
                return true;
            });

            materialsContainer.addView(card);
        }
    }

    private void showStockAdjustmentDialog(InventoryRepository.RawMaterialItem mat) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_manage_raw_stock);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView tvTitle = dialog.findViewById(R.id.tvDialogStockTitle);
        TextView tvSubtitle = dialog.findViewById(R.id.tvDialogStockSubtitle);
        EditText etQty = dialog.findViewById(R.id.etStockChangeQty);
        EditText etRemark = dialog.findViewById(R.id.etStockRemark);
        Button btnSave = dialog.findViewById(R.id.btnSaveStockAdjustment);

        if (tvTitle != null) tvTitle.setText("Stock Adjustment: " + mat.name);
        if (tvSubtitle != null) tvSubtitle.setText("Current Stock: " + mat.quantity + " " + mat.unit);

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String qtyStr = etQty != null ? etQty.getText().toString().trim() : "0";
                String remark = etRemark != null ? etRemark.getText().toString().trim() : "";

                double changeQty = 0.0;
                try { changeQty = Double.parseDouble(qtyStr); } catch (Exception unused) {}

                if (changeQty == 0) {
                    if (etQty != null) etQty.setError("Enter quantity change (+ or -)");
                    return;
                }

                InventoryRepository.getInstance().adjustStock(this, mat.id, changeQty, remark);
                Toast.makeText(this, "Stock updated!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
        }

        dialog.show();
    }

    private void showAddMaterialDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 40, 40, 40);

        TextView title = new TextView(this);
        title.setText("Add Raw Material / Ingredient 📦");
        title.setTextSize(18f);
        title.setTextColor(Color.parseColor("#1565C0"));
        title.setPadding(0, 0, 0, 20);
        layout.addView(title);

        EditText etName = new EditText(this);
        etName.setHint("Material Name (e.g. Fresh Paneer, Tomatoes)");
        layout.addView(etName);

        EditText etCategory = new EditText(this);
        etCategory.setHint("Category (Dairy, Vegetables, Spices)");
        layout.addView(etCategory);

        EditText etUnit = new EditText(this);
        etUnit.setHint("Unit (kg, g, L, ml, pcs)");
        layout.addView(etUnit);

        EditText etQty = new EditText(this);
        etQty.setHint("Opening Quantity");
        etQty.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etQty);

        EditText etRate = new EditText(this);
        etRate.setHint("Cost Per Unit (₹)");
        etRate.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etRate);

        Button btnSave = new Button(this);
        btnSave.setText("Save Material");
        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String cat = etCategory.getText().toString().trim();
            String unit = etUnit.getText().toString().trim();
            String qtyStr = etQty.getText().toString().trim();
            String rateStr = etRate.getText().toString().trim();

            if (name.isEmpty()) {
                etName.setError("Name required");
                return;
            }

            double qty = 0.0;
            double rate = 0.0;
            try { qty = Double.parseDouble(qtyStr); } catch (Exception unused) {}
            try { rate = Double.parseDouble(rateStr); } catch (Exception unused) {}

            InventoryRepository.RawMaterialItem newMat = new InventoryRepository.RawMaterialItem(null, name, cat, unit.isEmpty() ? "kg" : unit, qty, 5.0, rate);
            InventoryRepository.getInstance().addOrUpdateMaterial(this, newMat);

            Toast.makeText(this, "Raw material added!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
        layout.addView(btnSave);

        dialog.setContentView(layout);
        dialog.show();
    }

    private void showMaterialOptionsDialog(InventoryRepository.RawMaterialItem mat) {
        new AlertDialog.Builder(this)
                .setTitle(mat.name)
                .setItems(new String[]{"Adjust Stock", "Delete Material"}, (dialog, which) -> {
                    if (which == 0) {
                        showStockAdjustmentDialog(mat);
                    } else if (which == 1) {
                        Toast.makeText(this, "Material deleted", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}