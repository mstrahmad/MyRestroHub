package com.smartresto.personal;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.List;
import java.util.Locale;

public class BillHistoryActivity extends AppCompatActivity implements OrderRepository.OnOrderChangeListener {

    private Toolbar toolbarBillHistory;
    private EditText etBillSearch;
    private LinearLayout billsHistoryContainer;

    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_history);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();
        setupSearch();

        OrderRepository.getInstance().registerListener(this);
        refreshData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        OrderRepository.getInstance().unregisterListener(this);
    }

    @Override
    public void onOrdersChanged() {
        runOnUiThread(this::refreshData);
    }

    private void initViews() {
        toolbarBillHistory = findViewById(R.id.toolbarBillHistory);
        etBillSearch = findViewById(R.id.etBillSearch);
        billsHistoryContainer = findViewById(R.id.billsHistoryContainer);
    }

    private void setupToolbar() {
        if (toolbarBillHistory != null) {
            setSupportActionBar(toolbarBillHistory);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Bill History");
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

    private void setupSearch() {
        if (etBillSearch != null) {
            etBillSearch.addTextChangedListener(new TextWatcher() {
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
    }

    private void refreshData() {
        if (billsHistoryContainer == null) return;
        billsHistoryContainer.removeAllViews();

        List<OrderRepository.BillInvoice> invoiceList = OrderRepository.getInstance().getAllInvoices(this);
        LayoutInflater inflater = LayoutInflater.from(this);

        for (OrderRepository.BillInvoice inv : invoiceList) {
            if (!searchQuery.isEmpty()
                    && !inv.invoiceNo.toLowerCase(Locale.ROOT).contains(searchQuery.toLowerCase(Locale.ROOT))
                    && !inv.customerName.toLowerCase(Locale.ROOT).contains(searchQuery.toLowerCase(Locale.ROOT))
                    && !inv.customerPhone.contains(searchQuery)) {
                continue;
            }

            View card = inflater.inflate(R.layout.item_bill_history_card, billsHistoryContainer, false);
            TextView tvInvNo = card.findViewById(R.id.tvHistInvoiceNo);
            TextView tvDate = card.findViewById(R.id.tvHistDate);
            TextView tvCustomer = card.findViewById(R.id.tvHistCustomer);
            TextView tvAmount = card.findViewById(R.id.tvHistAmount);
            TextView tvType = card.findViewById(R.id.tvHistType);
            ImageButton btnShare = card.findViewById(R.id.btnShareHistBill);

            if (tvInvNo != null) tvInvNo.setText(inv.invoiceNo);
            if (tvDate != null) tvDate.setText(inv.dateStr);
            if (tvCustomer != null) tvCustomer.setText("Grahak: " + inv.customerName);
            if (tvAmount != null) tvAmount.setText(String.format(Locale.getDefault(), "₹ %.2f", inv.grandTotal));

            if (tvType != null) {
                tvType.setText(inv.paymentMode);
                if ("UDHAR".equalsIgnoreCase(inv.paymentMode) || "DUE".equalsIgnoreCase(inv.paymentMode)) {
                    tvType.setTextColor(Color.parseColor("#d32f2f"));
                    tvType.setBackgroundColor(Color.parseColor("#fce4ec"));
                } else if ("UPI".equalsIgnoreCase(inv.paymentMode)) {
                    tvType.setTextColor(Color.parseColor("#1565c0"));
                    tvType.setBackgroundColor(Color.parseColor("#e3f2fd"));
                } else {
                    tvType.setTextColor(Color.parseColor("#2e7d32"));
                    tvType.setBackgroundColor(Color.parseColor("#e8f5e9"));
                }
            }

            if (btnShare != null) {
                btnShare.setOnClickListener(v -> {
                    StringBuilder sb = new StringBuilder();
                    sb.append("Invoice: ").append(inv.invoiceNo).append("\n");
                    sb.append("Customer: ").append(inv.customerName).append("\n");
                    sb.append("Date: ").append(inv.dateStr).append("\n");
                    sb.append("Payment Mode: ").append(inv.paymentMode).append("\n");
                    sb.append("Total Amount: ₹ ").append(String.format(Locale.getDefault(), "%.2f", inv.grandTotal)).append("\n\n");
                    sb.append("ITEMS:\n");
                    for (OrderRepository.OrderItem item : inv.items) {
                        sb.append("• ").append(item.name).append(" x").append(item.quantity).append(" = ₹ ").append(item.price * item.quantity).append("\n");
                    }
                    PdfReportGenerator.generateAndSharePdf(this, "INVOICE_" + inv.invoiceNo, sb.toString());
                });
            }

            card.setOnClickListener(v ->
                Toast.makeText(this, "Invoice #" + inv.invoiceNo + " • Total: ₹" + (int) inv.grandTotal, Toast.LENGTH_SHORT).show()
            );

            billsHistoryContainer.addView(card);
        }
    }
}