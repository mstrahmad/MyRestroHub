package com.smartresto.personal;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

public class CustomerDetailActivity extends AppCompatActivity implements FinanceRepository.OnFinanceChangeListener {

    private TextView tvDetailName;
    private TextView tvDetailBalance;
    private LinearLayout transactionsContainer;
    private MaterialButton btnYouGave;
    private MaterialButton btnYouGot;

    private String partyId;
    private FinanceRepository.LedgerParty party;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_detail);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        partyId = getIntent().getStringExtra("PARTY_ID");
        if (partyId == null || partyId.isEmpty()) {
            Toast.makeText(this, "Party ID missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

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
        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailBalance = findViewById(R.id.tvDetailBalance);
        transactionsContainer = findViewById(R.id.transactionsContainer);
        btnYouGave = findViewById(R.id.btnYouGave);
        btnYouGot = findViewById(R.id.btnYouGot);
    }

    private void setupListeners() {
        if (btnYouGave != null) {
            btnYouGave.setOnClickListener(v -> showAddEntryDialog("GAVE"));
        }

        if (btnYouGot != null) {
            btnYouGot.setOnClickListener(v -> showAddEntryDialog("GOT"));
        }
    }

    private void refreshData() {
        party = FinanceRepository.getInstance().getPartyById(this, partyId);
        if (party == null) {
            finish();
            return;
        }

        if (tvDetailName != null) tvDetailName.setText(party.name);

        if (tvDetailBalance != null) {
            if (party.currentBalance > 0) {
                tvDetailBalance.setText(String.format(Locale.getDefault(), "₹ %.2f", party.currentBalance));
                tvDetailBalance.setTextColor(Color.parseColor("#388E3C"));
            } else if (party.currentBalance < 0) {
                tvDetailBalance.setText(String.format(Locale.getDefault(), "₹ %.2f", Math.abs(party.currentBalance)));
                tvDetailBalance.setTextColor(Color.parseColor("#D32F2F"));
            } else {
                tvDetailBalance.setText("₹ 0.00");
                tvDetailBalance.setTextColor(Color.parseColor("#212121"));
            }
        }

        populateTransactions();
    }

    private void populateTransactions() {
        if (transactionsContainer == null) return;
        transactionsContainer.removeAllViews();

        List<FinanceRepository.LedgerTransaction> list = FinanceRepository.getInstance().getTransactionsForParty(this, partyId);
        LayoutInflater inflater = LayoutInflater.from(this);

        for (FinanceRepository.LedgerTransaction t : list) {
            View row = inflater.inflate(R.layout.item_transaction, transactionsContainer, false);
            TextView tvDate = row.findViewById(R.id.tvTransDate);
            TextView tvRemark = row.findViewById(R.id.tvTransRemark);
            TextView tvAmount = row.findViewById(R.id.tvTransAmount);

            if (tvDate != null) tvDate.setText(t.dateStr);
            if (tvRemark != null) tvRemark.setText(t.note.isEmpty() ? t.type : t.note);

            if (tvAmount != null) {
                if ("GAVE".equalsIgnoreCase(t.type)) {
                    tvAmount.setText(String.format(Locale.getDefault(), "+ ₹ %.2f", t.amount));
                    tvAmount.setTextColor(Color.parseColor("#D32F2F"));
                } else {
                    tvAmount.setText(String.format(Locale.getDefault(), "- ₹ %.2f", t.amount));
                    tvAmount.setTextColor(Color.parseColor("#388E3C"));
                }
            }

            transactionsContainer.addView(row);
        }
    }

    private void showAddEntryDialog(String type) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_entry);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView tvTitle = dialog.findViewById(R.id.tvDialogEntryTitle);
        EditText etAmount = dialog.findViewById(R.id.etEntryAmount);
        EditText etRemark = dialog.findViewById(R.id.etEntryRemark);
        Button btnSave = dialog.findViewById(R.id.btnSaveEntry);

        if (tvTitle != null) {
            tvTitle.setText("GAVE".equals(type) ? "You Gave Credit (-)" : "You Got Payment (+)");
            tvTitle.setTextColor("GAVE".equals(type) ? Color.parseColor("#D32F2F") : Color.parseColor("#388E3C"));
        }

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                String amtStr = etAmount != null ? etAmount.getText().toString().trim() : "0";
                String remark = etRemark != null ? etRemark.getText().toString().trim() : "";

                double amt = 0.0;
                try { amt = Double.parseDouble(amtStr); } catch (Exception unused) {}

                if (amt <= 0) {
                    if (etAmount != null) etAmount.setError("Valid amount required!");
                    return;
                }

                FinanceRepository.getInstance().addLedgerTransaction(this, partyId, type, amt, remark);
                Toast.makeText(this, "Entry saved!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
        }

        dialog.show();
    }
}