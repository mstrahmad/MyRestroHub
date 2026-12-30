package com.smartresto.personal;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;
import java.util.Locale;

public class CashbookActivity extends AppCompatActivity implements FinanceRepository.OnFinanceChangeListener {

    private ImageButton btnBackCashbook;
    private TextView tvTotalIn;
    private TextView tvTotalOut;
    private TextView tvCashInDrawer;
    private TextView tvUpiInBank;
    private Button btnPrintDayClose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cashbook);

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
        btnBackCashbook = findViewById(R.id.btnBackCashbook);
        tvTotalIn = findViewById(R.id.tvTotalIn);
        tvTotalOut = findViewById(R.id.tvTotalOut);
        tvCashInDrawer = findViewById(R.id.tvCashInDrawer);
        tvUpiInBank = findViewById(R.id.tvUpiInBank);
        btnPrintDayClose = findViewById(R.id.btnPrintDayClose);
    }

    private void setupListeners() {
        if (btnBackCashbook != null) {
            btnBackCashbook.setOnClickListener(v -> finish());
        }

        if (btnPrintDayClose != null) {
            btnPrintDayClose.setOnClickListener(v ->
                Toast.makeText(this, "Printing Day-Close Z-Report...", Toast.LENGTH_SHORT).show()
            );
        }
    }

    private void refreshData() {
        List<FinanceRepository.CashbookEntry> entries = FinanceRepository.getInstance().getCashbookEntries(this);

        double totalIn = 0.0;
        double totalOut = 0.0;
        double cashDrawer = 0.0;
        double upiBank = 0.0;

        for (FinanceRepository.CashbookEntry e : entries) {
            if ("CASH_IN".equalsIgnoreCase(e.type)) {
                totalIn += e.amount;
                if ("CASH".equalsIgnoreCase(e.paymentMode)) {
                    cashDrawer += e.amount;
                } else if ("UPI".equalsIgnoreCase(e.paymentMode)) {
                    upiBank += e.amount;
                }
            } else if ("CASH_OUT".equalsIgnoreCase(e.type)) {
                totalOut += e.amount;
                if ("CASH".equalsIgnoreCase(e.paymentMode)) {
                    cashDrawer -= e.amount;
                } else if ("UPI".equalsIgnoreCase(e.paymentMode)) {
                    upiBank -= e.amount;
                }
            }
        }

        if (tvTotalIn != null) tvTotalIn.setText(String.format(Locale.getDefault(), "₹ %.2f", totalIn));
        if (tvTotalOut != null) tvTotalOut.setText(String.format(Locale.getDefault(), "₹ %.2f", totalOut));
        if (tvCashInDrawer != null) tvCashInDrawer.setText(String.format(Locale.getDefault(), "₹ %.2f", cashDrawer));
        if (tvUpiInBank != null) tvUpiInBank.setText(String.format(Locale.getDefault(), "₹ %.2f", upiBank));
    }
}