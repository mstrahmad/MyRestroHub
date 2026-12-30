package com.smartresto.personal;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

public class KhataActivity extends AppCompatActivity implements FinanceRepository.OnFinanceChangeListener {

    private ImageView btnBackKhata;
    private MaterialButton btnCustomerTab;
    private MaterialButton btnSupplierTab;
    private TextView tvTotalGive;
    private TextView tvTotalGet;
    private EditText etSearchCustomer;
    private MaterialButton btnSearch;
    private TextView tvListTitle;
    private TextView tvCustomerCount;
    private TextView tvEmptyCustomers;
    private LinearLayout customersContainer;
    private TextView tvEmptySuppliers;
    private LinearLayout suppliersContainer;
    private MaterialButton btnAddOffline;

    private String activeMode = "CUSTOMER"; // CUSTOMER or SUPPLIER
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_khata);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupListeners();

        FinanceRepository.getInstance().registerListener(this);
        refreshData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        FinanceRepository.getInstance().unregisterListener(this);
    }

    @Override
    public void onFinanceChanged() {
        runOnUiThread(this::refreshData);
    }

    private void initViews() {
        btnBackKhata = findViewById(R.id.btnBackKhata);
        btnCustomerTab = findViewById(R.id.btnCustomerTab);
        btnSupplierTab = findViewById(R.id.btnSupplierTab);
        tvTotalGive = findViewById(R.id.tvTotalGive);
        tvTotalGet = findViewById(R.id.tvTotalGet);
        etSearchCustomer = findViewById(R.id.etSearchCustomer);
        btnSearch = findViewById(R.id.btnSearch);
        tvListTitle = findViewById(R.id.tvListTitle);
        tvCustomerCount = findViewById(R.id.tvCustomerCount);
        tvEmptyCustomers = findViewById(R.id.tvEmptyCustomers);
        customersContainer = findViewById(R.id.customersContainer);
        tvEmptySuppliers = findViewById(R.id.tvEmptySuppliers);
        suppliersContainer = findViewById(R.id.suppliersContainer);
        btnAddOffline = findViewById(R.id.btnAddOffline);
    }

    private void setupListeners() {
        if (btnBackKhata != null) {
            btnBackKhata.setOnClickListener(v -> finish());
        }

        if (btnCustomerTab != null) {
            btnCustomerTab.setOnClickListener(v -> {
                activeMode = "CUSTOMER";
                btnCustomerTab.setBackgroundColor(Color.parseColor("#1565C0"));
                btnSupplierTab.setBackgroundColor(Color.parseColor("#E65100"));
                if (btnAddOffline != null) btnAddOffline.setText("+  Add Customer");
                refreshData();
            });
        }

        if (btnSupplierTab != null) {
            btnSupplierTab.setOnClickListener(v -> {
                activeMode = "SUPPLIER";
                btnSupplierTab.setBackgroundColor(Color.parseColor("#1565C0"));
                btnCustomerTab.setBackgroundColor(Color.parseColor("#E65100"));
                if (btnAddOffline != null) btnAddOffline.setText("+  Add Supplier");
                refreshData();
            });
        }

        if (etSearchCustomer != null) {
            etSearchCustomer.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    searchQuery = s != null ? s.toString().trim() : "";
                    refreshData();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        if (btnAddOffline != null) {
            btnAddOffline.setOnClickListener(v -> showAddPartyDialog());
        }
    }

    private void refreshData() {
        List<FinanceRepository.LedgerParty> allParties = FinanceRepository.getInstance().getParties(this, activeMode);

        double totalGive = 0.0;
        double totalGet = 0.0;

        for (FinanceRepository.LedgerParty p : allParties) {
            if (p.currentBalance > 0) {
                totalGet += p.currentBalance;
            } else if (p.currentBalance < 0) {
                totalGive += Math.abs(p.currentBalance);
            }
        }

        if (tvTotalGive != null) tvTotalGive.setText(String.format(Locale.getDefault(), "₹ %.0f", totalGive));
        if (tvTotalGet != null) tvTotalGet.setText(String.format(Locale.getDefault(), "₹ %.0f", totalGet));

        if ("CUSTOMER".equals(activeMode)) {
            if (tvListTitle != null) tvListTitle.setText("ALL CUSTOMERS");
            if (suppliersContainer != null) suppliersContainer.setVisibility(View.GONE);
            if (tvEmptySuppliers != null) tvEmptySuppliers.setVisibility(View.GONE);

            populateParties(allParties, customersContainer, tvEmptyCustomers, tvCustomerCount);
        } else {
            if (tvListTitle != null) tvListTitle.setText("ALL SUPPLIERS");
            if (customersContainer != null) customersContainer.setVisibility(View.GONE);
            if (tvEmptyCustomers != null) tvEmptyCustomers.setVisibility(View.GONE);

            populateParties(allParties, suppliersContainer, tvEmptySuppliers, tvCustomerCount);
        }
    }

    private void populateParties(List<FinanceRepository.LedgerParty> partyList, LinearLayout container, TextView tvEmpty, TextView tvCount) {
        if (container == null) return;
        container.removeAllViews();
        container.setVisibility(View.VISIBLE);

        int count = 0;
        LayoutInflater inflater = LayoutInflater.from(this);

        for (FinanceRepository.LedgerParty party : partyList) {
            if (!searchQuery.isEmpty() && !party.name.toLowerCase(Locale.ROOT).contains(searchQuery.toLowerCase(Locale.ROOT))
                    && !party.phone.contains(searchQuery)) {
                continue;
            }

            count++;
            View card = inflater.inflate(R.layout.item_customer, container, false);
            TextView tvAvatar = card.findViewById(R.id.tvCustAvatar);
            TextView tvName = card.findViewById(R.id.tvCustName);
            TextView tvEmail = card.findViewById(R.id.tvCustEmail);
            TextView tvBal = card.findViewById(R.id.tvCustBal);

            if (tvAvatar != null && party.name != null && !party.name.isEmpty()) {
                tvAvatar.setText(String.valueOf(party.name.charAt(0)).toUpperCase(Locale.ROOT));
            }
            if (tvName != null) tvName.setText(party.name);
            if (tvEmail != null) tvEmail.setText(party.phone.isEmpty() ? "Offline Account" : party.phone);

            if (tvBal != null) {
                if (party.currentBalance > 0) {
                    tvBal.setText(String.format(Locale.getDefault(), "Gets ₹ %.0f", party.currentBalance));
                    tvBal.setTextColor(Color.parseColor("#388E3C"));
                } else if (party.currentBalance < 0) {
                    tvBal.setText(String.format(Locale.getDefault(), "Gives ₹ %.0f", Math.abs(party.currentBalance)));
                    tvBal.setTextColor(Color.parseColor("#D32F2F"));
                } else {
                    tvBal.setText("₹ 0");
                    tvBal.setTextColor(Color.parseColor("#1565C0"));
                }
            }

            card.setOnClickListener(v -> {
                Intent intent = new Intent(this, CustomerDetailActivity.class);
                intent.putExtra("PARTY_ID", party.id);
                startActivity(intent);
            });

            container.addView(card);
        }

        if (tvCount != null) {
            tvCount.setText(count + " " + (activeMode.equalsIgnoreCase("CUSTOMER") ? "customers" : "suppliers"));
        }

        if (tvEmpty != null) {
            tvEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
        }
    }

    private void showAddPartyDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_customer);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView tvTitle = dialog.findViewById(R.id.tvAddCustomerTitle);
        EditText etName = dialog.findViewById(R.id.etCustomerSearchName);
        EditText etPhone = dialog.findViewById(R.id.etCustomerMobile);
        EditText etOpening = dialog.findViewById(R.id.etOpeningBalance);
        Button btnCancel = dialog.findViewById(R.id.btnCancelCustomer);
        Button btnSave = dialog.findViewById(R.id.btnSaveCustomer);

        if (tvTitle != null) {
            tvTitle.setText("Add " + ("CUSTOMER".equalsIgnoreCase(activeMode) ? "Customer" : "Supplier"));
        }

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String name = etName != null ? etName.getText().toString().trim() : "";
                String phone = etPhone != null ? etPhone.getText().toString().trim() : "";
                String openingStr = etOpening != null ? etOpening.getText().toString().trim() : "0";

                if (name.isEmpty()) {
                    if (etName != null) etName.setError("Name required!");
                    return;
                }

                double opening = 0.0;
                try { opening = Double.parseDouble(openingStr); } catch (Exception unused) {}

                FinanceRepository.LedgerParty newParty = new FinanceRepository.LedgerParty(null, name, phone, activeMode, opening);
                FinanceRepository.getInstance().addOrUpdateParty(this, newParty);

                Toast.makeText(this, ("CUSTOMER".equalsIgnoreCase(activeMode) ? "Customer" : "Supplier") + " added!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
        }

        dialog.show();
    }
}