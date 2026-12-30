package com.smartresto.personal;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AnalyticsActivity extends AppCompatActivity {

    private Toolbar toolbarAnalytics;
    private TextView tvTotalRevenue;
    private TextView tvTotalOrders;
    private TextView tvTotalExpense;
    private TextView tvNetProfit;
    private TextView tvCashAmount;
    private TextView tvUpiAmount;
    private TextView tvUdharAmount;
    private LinearLayout trendingProductsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();
        calculateAnalytics();
    }

    private void initViews() {
        toolbarAnalytics = findViewById(R.id.toolbarAnalytics);
        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        tvTotalOrders = findViewById(R.id.tvTotalOrders);
        tvTotalExpense = findViewById(R.id.tvTotalExpense);
        tvNetProfit = findViewById(R.id.tvNetProfit);
        tvCashAmount = findViewById(R.id.tvCashAmount);
        tvUpiAmount = findViewById(R.id.tvUpiAmount);
        tvUdharAmount = findViewById(R.id.tvUdharAmount);
        trendingProductsContainer = findViewById(R.id.trendingProductsContainer);
    }

    private void setupToolbar() {
        if (toolbarAnalytics != null) {
            setSupportActionBar(toolbarAnalytics);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("📊 Restaurant Analytics");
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

    private void calculateAnalytics() {
        List<OrderRepository.BillInvoice> invoices = OrderRepository.getInstance().getAllInvoices(this);
        List<FinanceRepository.ExpenseEntry> expenses = FinanceRepository.getInstance().getExpenses(this);

        double totalRevenue = 0.0;
        double cashTotal = 0.0;
        double upiTotal = 0.0;
        double udharTotal = 0.0;

        Map<String, Integer> itemSalesMap = new HashMap<>();

        for (OrderRepository.BillInvoice inv : invoices) {
            totalRevenue += inv.grandTotal;
            if ("CASH".equalsIgnoreCase(inv.paymentMode)) {
                cashTotal += inv.grandTotal;
            } else if ("UPI".equalsIgnoreCase(inv.paymentMode)) {
                upiTotal += inv.grandTotal;
            } else if ("UDHAR".equalsIgnoreCase(inv.paymentMode) || "DUE".equalsIgnoreCase(inv.paymentMode)) {
                udharTotal += inv.grandTotal;
            }

            for (OrderRepository.OrderItem item : inv.items) {
                int prevCount = itemSalesMap.getOrDefault(item.name, 0);
                itemSalesMap.put(item.name, prevCount + item.quantity);
            }
        }

        double totalExpense = 0.0;
        for (FinanceRepository.ExpenseEntry exp : expenses) {
            totalExpense += exp.amount;
        }

        double netProfit = totalRevenue - totalExpense;

        if (tvTotalRevenue != null) tvTotalRevenue.setText(String.format(Locale.getDefault(), "₹ %.2f", totalRevenue));
        if (tvTotalOrders != null) tvTotalOrders.setText(String.valueOf(invoices.size()));
        if (tvTotalExpense != null) tvTotalExpense.setText(String.format(Locale.getDefault(), "₹ %.2f", totalExpense));
        if (tvNetProfit != null) tvNetProfit.setText(String.format(Locale.getDefault(), "₹ %.2f", netProfit));

        if (tvCashAmount != null) tvCashAmount.setText(String.format(Locale.getDefault(), "₹ %.2f", cashTotal));
        if (tvUpiAmount != null) tvUpiAmount.setText(String.format(Locale.getDefault(), "₹ %.2f", upiTotal));
        if (tvUdharAmount != null) tvUdharAmount.setText(String.format(Locale.getDefault(), "₹ %.2f", udharTotal));

        // Populate trending products
        if (trendingProductsContainer != null) {
            trendingProductsContainer.removeAllViews();
            for (Map.Entry<String, Integer> entry : itemSalesMap.entrySet()) {
                TextView itemRow = new TextView(this);
                itemRow.setText(String.format(Locale.getDefault(), "🔥 %s — Sold: %d portions", entry.getKey(), entry.getValue()));
                itemRow.setTextColor(Color.parseColor("#1e293b"));
                itemRow.setTextSize(14f);
                itemRow.setPadding(0, 6, 0, 6);
                trendingProductsContainer.addView(itemRow);
            }
        }
    }
}