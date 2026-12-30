package com.smartresto.personal;

import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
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

public class StaffDetailActivity extends AppCompatActivity {

    private TextView tvWorkerHeader;
    private TextView tvWorkerInfo;
    private EditText etReportMonth;
    private MaterialButton btnRefreshReport;
    private MaterialButton btnSharePdf;
    private MaterialButton btnOpenAttendance;
    private MaterialButton btnOpenMoney;
    private TextView tvSalarySummary;
    private MaterialButton btnViewSalarySlip;
    private LinearLayout llAttendanceHistory;
    private LinearLayout llLedgerHistory;

    private String staffId;
    private StaffRepository.StaffMember staffMember;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_detail);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        staffId = getIntent().getStringExtra("STAFF_ID");
        if (staffId == null || staffId.isEmpty()) {
            Toast.makeText(this, "Staff ID missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadStaffData();
        setupListeners();
    }

    private void initViews() {
        tvWorkerHeader = findViewById(R.id.tvWorkerHeader);
        tvWorkerInfo = findViewById(R.id.tvWorkerInfo);
        etReportMonth = findViewById(R.id.etReportMonth);
        btnRefreshReport = findViewById(R.id.btnRefreshReport);
        btnSharePdf = findViewById(R.id.btnSharePdf);
        btnOpenAttendance = findViewById(R.id.btnOpenAttendance);
        btnOpenMoney = findViewById(R.id.btnOpenMoney);
        tvSalarySummary = findViewById(R.id.tvSalarySummary);
        btnViewSalarySlip = findViewById(R.id.btnViewSalarySlip);
        llAttendanceHistory = findViewById(R.id.llAttendanceHistory);
        llLedgerHistory = findViewById(R.id.llLedgerHistory);
    }

    private void loadStaffData() {
        staffMember = StaffRepository.getInstance().getStaffById(this, staffId);
        if (staffMember == null) {
            Toast.makeText(this, "Staff member not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvWorkerHeader.setText(staffMember.name);
        tvWorkerInfo.setText(staffMember.designation + " • 📞 " + staffMember.phone);

        if (etReportMonth != null && (etReportMonth.getText() == null || etReportMonth.getText().toString().isEmpty())) {
            etReportMonth.setText("2026-09");
        }

        refreshAttendanceAndLedger();
    }

    private void refreshAttendanceAndLedger() {
        List<StaffRepository.AttendanceRecord> attendanceList = StaffRepository.getInstance().getAttendanceForStaff(this, staffId);
        List<StaffRepository.StaffTransaction> transList = StaffRepository.getInstance().getTransactionsForStaff(this, staffId);

        int presentCount = 0;
        int halfDayCount = 0;
        int absentCount = 0;
        for (StaffRepository.AttendanceRecord ar : attendanceList) {
            if ("PRESENT".equalsIgnoreCase(ar.status)) presentCount++;
            else if ("HALF_DAY".equalsIgnoreCase(ar.status)) halfDayCount++;
            else if ("ABSENT".equalsIgnoreCase(ar.status)) absentCount++;
        }

        double totalEarned = (presentCount * staffMember.dailyRate) + (halfDayCount * staffMember.dailyRate * 0.5);
        double totalAdvance = 0.0;
        for (StaffRepository.StaffTransaction st : transList) {
            if ("ADVANCE".equalsIgnoreCase(st.type) || "DEDUCTION".equalsIgnoreCase(st.type)) {
                totalAdvance += st.amount;
            }
        }
        double netBal = totalEarned - totalAdvance;

        if (tvSalarySummary != null) {
            tvSalarySummary.setVisibility(View.VISIBLE);
            tvSalarySummary.setText(String.format(Locale.getDefault(),
                    "Present: %d days | Earned: ₹ %.2f | Advance Paid: ₹ %.2f | Net: ₹ %.2f",
                    presentCount, totalEarned, totalAdvance, netBal));
        }

        // Render attendance items
        if (llAttendanceHistory != null) {
            llAttendanceHistory.removeAllViews();
            for (StaffRepository.AttendanceRecord ar : attendanceList) {
                TextView item = new TextView(this);
                item.setText(String.format(Locale.getDefault(), "📅 %s : %s (%s - %s)", ar.dateStr, ar.status, ar.checkInTime, ar.checkOutTime));
                item.setTextColor(Color.parseColor("#1e293b"));
                item.setTextSize(13f);
                item.setPadding(0, 4, 0, 4);
                llAttendanceHistory.addView(item);
            }
        }

        // Render ledger items
        if (llLedgerHistory != null) {
            llLedgerHistory.removeAllViews();
            for (StaffRepository.StaffTransaction st : transList) {
                TextView item = new TextView(this);
                item.setText(String.format(Locale.getDefault(), "💳 %s : %s - ₹ %.2f (%s)", st.dateStr, st.type, st.amount, st.note));
                item.setTextColor(Color.parseColor("#1e293b"));
                item.setTextSize(13f);
                item.setPadding(0, 4, 0, 4);
                llLedgerHistory.addView(item);
            }
        }
    }

    private void setupListeners() {
        if (btnRefreshReport != null) {
            btnRefreshReport.setOnClickListener(v -> refreshAttendanceAndLedger());
        }

        if (btnSharePdf != null) {
            btnSharePdf.setOnClickListener(v ->
                Toast.makeText(this, "Generating Staff Report PDF...", Toast.LENGTH_SHORT).show()
            );
        }

        if (btnOpenAttendance != null) {
            btnOpenAttendance.setOnClickListener(v -> showMarkAttendanceDialog());
        }

        if (btnOpenMoney != null) {
            btnOpenMoney.setOnClickListener(v -> showAddTransactionDialog());
        }

        if (btnViewSalarySlip != null) {
            btnViewSalarySlip.setOnClickListener(v -> showSalarySlipDialog());
        }
    }

    private void showMarkAttendanceDialog() {
        String[] options = new String[]{"Mark Present 🟢", "Mark Half Day 🟡", "Mark Absent 🔴"};
        new AlertDialog.Builder(this)
                .setTitle("Mark Today's Attendance")
                .setItems(options, (dialog, which) -> {
                    String status = "PRESENT";
                    if (which == 1) status = "HALF_DAY";
                    else if (which == 2) status = "ABSENT";

                    StaffRepository.getInstance().recordAttendance(this, staffId, "2026-09-02", status);
                    Toast.makeText(this, "Attendance marked as " + status, Toast.LENGTH_SHORT).show();
                    refreshAttendanceAndLedger();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddTransactionDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 40, 40, 40);

        TextView title = new TextView(this);
        title.setText("Record Advance / Payment 💵");
        title.setTextSize(18f);
        title.setTextColor(Color.parseColor("#1565C0"));
        title.setPadding(0, 0, 0, 20);
        layout.addView(title);

        EditText etAmount = new EditText(this);
        etAmount.setHint("Amount (₹)");
        etAmount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etAmount);

        EditText etNote = new EditText(this);
        etNote.setHint("Note (e.g. Festival Advance)");
        layout.addView(etNote);

        Button btnSave = new Button(this);
        btnSave.setText("Save Advance");
        btnSave.setOnClickListener(v -> {
            String amtStr = etAmount.getText().toString().trim();
            String note = etNote.getText().toString().trim();
            double amt = 0.0;
            try { amt = Double.parseDouble(amtStr); } catch (Exception unused) {}
            if (amt <= 0) {
                etAmount.setError("Enter valid amount");
                return;
            }
            StaffRepository.getInstance().recordTransaction(this, staffId, "ADVANCE", amt, note);
            Toast.makeText(this, "Advance recorded!", Toast.LENGTH_SHORT).show();
            refreshAttendanceAndLedger();
            dialog.dismiss();
        });
        layout.addView(btnSave);

        dialog.setContentView(layout);
        dialog.show();
    }

    private void showSalarySlipDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.layout_salary_slip);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView tvMonth = dialog.findViewById(R.id.tvSlipMonth);
        TextView tvType = dialog.findViewById(R.id.tvSlipType);
        TextView tvPresent = dialog.findViewById(R.id.tvSlipPresent);
        TextView tvPerDay = dialog.findViewById(R.id.tvSlipPerDay);
        TextView tvEarned = dialog.findViewById(R.id.tvSlipEarned);
        TextView tvAdvance = dialog.findViewById(R.id.tvSlipAdvance);
        TextView tvNet = dialog.findViewById(R.id.tvSlipNetBal);
        Button btnClose = dialog.findViewById(R.id.btnCloseSlip);

        List<StaffRepository.AttendanceRecord> attendanceList = StaffRepository.getInstance().getAttendanceForStaff(this, staffId);
        List<StaffRepository.StaffTransaction> transList = StaffRepository.getInstance().getTransactionsForStaff(this, staffId);

        int presentCount = 0;
        int halfDayCount = 0;
        for (StaffRepository.AttendanceRecord ar : attendanceList) {
            if ("PRESENT".equalsIgnoreCase(ar.status)) presentCount++;
            else if ("HALF_DAY".equalsIgnoreCase(ar.status)) halfDayCount++;
        }

        double earned = (presentCount * staffMember.dailyRate) + (halfDayCount * staffMember.dailyRate * 0.5);
        double advance = 0.0;
        for (StaffRepository.StaffTransaction st : transList) {
            if ("ADVANCE".equalsIgnoreCase(st.type) || "DEDUCTION".equalsIgnoreCase(st.type)) {
                advance += st.amount;
            }
        }
        double net = earned - advance;

        if (tvMonth != null) tvMonth.setText("2026-09");
        if (tvType != null) tvType.setText(staffMember.salaryType);
        if (tvPresent != null) tvPresent.setText(String.valueOf(presentCount));
        if (tvPerDay != null) tvPerDay.setText(String.format(Locale.getDefault(), "₹ %.0f", staffMember.dailyRate));
        if (tvEarned != null) tvEarned.setText(String.format(Locale.getDefault(), "₹ %.2f", earned));
        if (tvAdvance != null) tvAdvance.setText(String.format(Locale.getDefault(), "- ₹ %.2f", advance));
        if (tvNet != null) tvNet.setText(String.format(Locale.getDefault(), "₹ %.2f", net));

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }
}