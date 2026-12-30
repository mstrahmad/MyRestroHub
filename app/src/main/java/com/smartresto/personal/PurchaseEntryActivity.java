package com.smartresto.personal;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PurchaseEntryActivity extends AppCompatActivity {

    private Toolbar toolbarPurchase;
    private EditText etSupplierName;
    private EditText etSupplierBillNo;
    private TextView tvPurchaseDate;
    private AutoCompleteTextView etSearchItem;
    private EditText etBuyQty;
    private EditText etBuyPrice;
    private MaterialButton btnAddItemToGrid;
    private LinearLayout purchaseItemsContainer;
    private EditText etPurPaid;
    private Spinner spinnerPurPaymentMode;
    private TextView tvPurGrandTotal;
    private TextView tvPurBalance;
    private MaterialButton btnSavePurchase;

    private final List<InventoryRepository.PurchaseItem> cartPurchaseItems = new ArrayList<>();
    private final List<InventoryRepository.RawMaterialItem> availableMaterials = new ArrayList<>();
    private InventoryRepository.RawMaterialItem selectedMaterial = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_purchase_entry);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();
        setupSpinner();
        setupMaterialSearch();
        setupListeners();
    }

    private void initViews() {
        toolbarPurchase = findViewById(R.id.toolbarPurchase);
        etSupplierName = findViewById(R.id.etSupplierName);
        etSupplierBillNo = findViewById(R.id.etSupplierBillNo);
        tvPurchaseDate = findViewById(R.id.tvPurchaseDate);
        etSearchItem = findViewById(R.id.etSearchItem);
        etBuyQty = findViewById(R.id.etBuyQty);
        etBuyPrice = findViewById(R.id.etBuyPrice);
        btnAddItemToGrid = findViewById(R.id.btnAddItemToGrid);
        purchaseItemsContainer = findViewById(R.id.purchaseItemsContainer);
        etPurPaid = findViewById(R.id.etPurPaid);
        spinnerPurPaymentMode = findViewById(R.id.spinnerPurPaymentMode);
        tvPurGrandTotal = findViewById(R.id.tvPurGrandTotal);
        tvPurBalance = findViewById(R.id.tvPurBalance);
        btnSavePurchase = findViewById(R.id.btnSavePurchase);
    }

    private void setupToolbar() {
        if (toolbarPurchase != null) {
            setSupportActionBar(toolbarPurchase);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Purchase Entry");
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

    private void setupSpinner() {
        if (spinnerPurPaymentMode != null) {
            String[] modes = new String[]{"CASH", "UPI", "CREDIT / UDHAR"};
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, modes);
            spinnerPurPaymentMode.setAdapter(adapter);
        }
    }

    private void setupMaterialSearch() {
        availableMaterials.clear();
        availableMaterials.addAll(InventoryRepository.getInstance().getAllMaterials(this));

        List<String> names = new ArrayList<>();
        for (InventoryRepository.RawMaterialItem mat : availableMaterials) {
            names.add(mat.name);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names);
        if (etSearchItem != null) {
            etSearchItem.setAdapter(adapter);
            etSearchItem.setOnItemClickListener((parent, view, position, id) -> {
                String selectedName = (String) parent.getItemAtPosition(position);
                for (InventoryRepository.RawMaterialItem mat : availableMaterials) {
                    if (mat.name.equalsIgnoreCase(selectedName)) {
                        selectedMaterial = mat;
                        if (etBuyPrice != null) etBuyPrice.setText(String.valueOf((int) mat.costPerUnit));
                        break;
                    }
                }
            });
        }
    }

    private void setupListeners() {
        if (btnAddItemToGrid != null) {
            btnAddItemToGrid.setOnClickListener(v -> addMaterialToPurchaseCart());
        }

        if (btnSavePurchase != null) {
            btnSavePurchase.setOnClickListener(v -> savePurchase());
        }
    }

    private void addMaterialToPurchaseCart() {
        String name = etSearchItem.getText() != null ? etSearchItem.getText().toString().trim() : "";
        String qtyStr = etBuyQty.getText() != null ? etBuyQty.getText().toString().trim() : "0";
        String priceStr = etBuyPrice.getText() != null ? etBuyPrice.getText().toString().trim() : "0";

        if (name.isEmpty()) {
            etSearchItem.setError("Select material name");
            return;
        }

        double qty = 0.0;
        double price = 0.0;
        try { qty = Double.parseDouble(qtyStr); } catch (Exception unused) {}
        try { price = Double.parseDouble(priceStr); } catch (Exception unused) {}

        if (qty <= 0 || price <= 0) {
            Toast.makeText(this, "Enter valid quantity and buy rate", Toast.LENGTH_SHORT).show();
            return;
        }

        String matId = selectedMaterial != null ? selectedMaterial.id : "mat_" + System.currentTimeMillis();
        String unit = selectedMaterial != null ? selectedMaterial.unit : "kg";

        InventoryRepository.PurchaseItem pItem = new InventoryRepository.PurchaseItem(matId, name, qty, unit, price, 5.0);
        cartPurchaseItems.add(pItem);

        etSearchItem.setText("");
        etBuyQty.setText("");
        etBuyPrice.setText("");
        selectedMaterial = null;

        updatePurchaseItemsUI();
    }

    private void updatePurchaseItemsUI() {
        if (purchaseItemsContainer == null) return;
        purchaseItemsContainer.removeAllViews();

        double grandTotal = 0.0;
        LayoutInflater inflater = LayoutInflater.from(this);

        for (InventoryRepository.PurchaseItem item : cartPurchaseItems) {
            grandTotal += item.lineTotal;

            View row = inflater.inflate(R.layout.item_purchase_entry, purchaseItemsContainer, false);
            TextView tvName = row.findViewById(R.id.tvPurItemName);
            TextView tvDetails = row.findViewById(R.id.tvPurItemDetails);
            TextView tvTotal = row.findViewById(R.id.tvPurItemTotal);

            if (tvName != null) tvName.setText(item.name);
            if (tvDetails != null) tvDetails.setText(String.format(Locale.getDefault(), "%.1f %s x ₹ %.0f", item.quantity, item.unit, item.buyRate));
            if (tvTotal != null) tvTotal.setText(String.format(Locale.getDefault(), "₹ %.2f", item.lineTotal));

            purchaseItemsContainer.addView(row);
        }

        String paidStr = etPurPaid.getText() != null ? etPurPaid.getText().toString().trim() : "0";
        double paid = 0.0;
        try { paid = Double.parseDouble(paidStr); } catch (Exception unused) {}

        double balance = Math.max(0, grandTotal - paid);

        if (tvPurGrandTotal != null) tvPurGrandTotal.setText(String.format(Locale.getDefault(), "Grand Total: ₹ %.2f", grandTotal));
        if (tvPurBalance != null) tvPurBalance.setText(String.format(Locale.getDefault(), "Balance Due: ₹ %.2f", balance));
    }

    private void savePurchase() {
        if (cartPurchaseItems.isEmpty()) {
            Toast.makeText(this, "Add purchase items first!", Toast.LENGTH_SHORT).show();
            return;
        }

        String supplierName = etSupplierName.getText() != null ? etSupplierName.getText().toString().trim() : "General Supplier";
        String billNo = etSupplierBillNo.getText() != null ? etSupplierBillNo.getText().toString().trim() : "BILL-" + (int)(1000 + Math.random() * 9000);
        String paidStr = etPurPaid.getText() != null ? etPurPaid.getText().toString().trim() : "0";
        String payMode = spinnerPurPaymentMode != null && spinnerPurPaymentMode.getSelectedItem() != null ? spinnerPurPaymentMode.getSelectedItem().toString() : "CASH";

        double paidAmount = 0.0;
        try { paidAmount = Double.parseDouble(paidStr); } catch (Exception unused) {}

        InventoryRepository.PurchaseRecord record = new InventoryRepository.PurchaseRecord(
                null,
                supplierName.isEmpty() ? "General Supplier" : supplierName,
                billNo,
                null,
                new ArrayList<>(cartPurchaseItems),
                0.0,
                0.0,
                paidAmount,
                payMode
        );

        InventoryRepository.getInstance().recordPurchase(this, record);

        Toast.makeText(this, "Purchase saved & material stock updated!", Toast.LENGTH_LONG).show();
        finish();
    }
}