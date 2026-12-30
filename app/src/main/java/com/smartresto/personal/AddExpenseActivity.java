package com.smartresto.personal;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.List;
import java.util.Locale;

public class AddExpenseActivity extends AppCompatActivity implements FinanceRepository.OnFinanceChangeListener {

    private Toolbar toolbarExpense;
    private EditText etExpenseAmount;
    private Spinner spinnerExpenseCategory;
    private EditText etExpenseNote;
    private Button btnSaveExpense;
    private LinearLayout llExpenseHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();
        setupSpinner();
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
        toolbarExpense = findViewById(R.id.toolbarExpense);
        etExpenseAmount = findViewById(R.id.etExpenseAmount);
        spinnerExpenseCategory = findViewById(R.id.spinnerExpenseCategory);
        etExpenseNote = findViewById(R.id.etExpenseNote);
        btnSaveExpense = findViewById(R.id.btnSaveExpense);
        llExpenseHistory = findViewById(R.id.llExpenseHistory);
    }

    private void setupToolbar() {
        if (toolbarExpense != null) {
            setSupportActionBar(toolbarExpense);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Add Expense");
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
        if (spinnerExpenseCategory != null) {
            String[] categories = new String[]{"Vegetables & Supplies", "Gas & Fuel", "Staff Tea & Snacks", "Electricity & Water", "Rent", "Repairs & Maintenance", "Others"};
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
            spinnerExpenseCategory.setAdapter(adapter);
        }
    }

    private void setupListeners() {
        if (btnSaveExpense != null) {
            btnSaveExpense.setOnClickListener(v -> saveExpense());
        }
    }

    private void saveExpense() {
        String amtStr = etExpenseAmount.getText() != null ? etExpenseAmount.getText().toString().trim() : "0";
        String category = spinnerExpenseCategory != null && spinnerExpenseCategory.getSelectedItem() != null ? spinnerExpenseCategory.getSelectedItem().toString() : "Others";
        String note = etExpenseNote.getText() != null ? etExpenseNote.getText().toString().trim() : "";

        double amt = 0.0;
        try { amt = Double.parseDouble(amtStr); } catch (Exception unused) {}

        if (amt <= 0) {
            etExpenseAmount.setError("Valid expense amount required!");
            return;
        }

        FinanceRepository.ExpenseEntry entry = new FinanceRepository.ExpenseEntry(null, null, category, amt, "CASH", note);
        FinanceRepository.getInstance().addExpense(this, entry);

        Toast.makeText(this, "Expense recorded!", Toast.LENGTH_SHORT).show();
        etExpenseAmount.setText("");
        etExpenseNote.setText("");
    }

    private void refreshData() {
        if (llExpenseHistory == null) return;
        llExpenseHistory.removeAllViews();

        List<FinanceRepository.ExpenseEntry> list = FinanceRepository.getInstance().getExpenses(this);
        LayoutInflater inflater = LayoutInflater.from(this);

        for (FinanceRepository.ExpenseEntry exp : list) {
            View card = inflater.inflate(R.layout.item_expense, llExpenseHistory, false);
            TextView tvCat = card.findViewById(R.id.tvExpenseCategory);
            TextView tvNote = card.findViewById(R.id.tvExpenseNote);
            TextView tvDate = card.findViewById(R.id.tvExpenseDate);
            TextView tvAmt = card.findViewById(R.id.tvExpenseAmount);

            if (tvCat != null) tvCat.setText(exp.category);
            if (tvNote != null) tvNote.setText(exp.note.isEmpty() ? "No details" : exp.note);
            if (tvDate != null) tvDate.setText(exp.dateStr);
            if (tvAmt != null) tvAmt.setText(String.format(Locale.getDefault(), "- ₹ %.2f", exp.amount));

            card.setOnLongClickListener(v -> {
                new AlertDialog.Builder(this)
                        .setTitle("Delete Expense")
                        .setMessage("Delete expense entry of ₹" + (int) exp.amount + "?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            FinanceRepository.getInstance().deleteExpense(this, exp.id);
                            Toast.makeText(this, "Expense deleted", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
                return true;
            });

            llExpenseHistory.addView(card);
        }
    }
}