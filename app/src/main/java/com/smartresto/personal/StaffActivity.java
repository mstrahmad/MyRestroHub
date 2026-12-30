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
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.List;

public class StaffActivity extends AppCompatActivity implements StaffRepository.OnStaffChangeListener {

    private Toolbar toolbarStaff;
    private MaterialButton btnShowRiderQr;
    private LinearLayout staffContainer;
    private LinearLayout ridersContainer;
    private ExtendedFloatingActionButton fabAddStaff;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();
        setupListeners();

        StaffRepository.getInstance().registerListener(this);
        refreshData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        StaffRepository.getInstance().unregisterListener(this);
    }

    @Override
    public void onStaffChanged() {
        runOnUiThread(this::refreshData);
    }

    private void initViews() {
        toolbarStaff = findViewById(R.id.toolbarStaff);
        btnShowRiderQr = findViewById(R.id.btnShowRiderQr);
        staffContainer = findViewById(R.id.staffContainer);
        ridersContainer = findViewById(R.id.ridersContainer);
        fabAddStaff = findViewById(R.id.fabAddStaff);
    }

    private void setupToolbar() {
        if (toolbarStaff != null) {
            setSupportActionBar(toolbarStaff);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Manage Staff");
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
        if (btnShowRiderQr != null) {
            btnShowRiderQr.setOnClickListener(v -> showRiderQrDialog());
        }

        if (fabAddStaff != null) {
            fabAddStaff.setOnClickListener(v -> startActivity(new Intent(this, StaffFormActivity.class)));
        }
    }

    private void refreshData() {
        populateStaffList();
        populateRiderList();
    }

    private void populateStaffList() {
        if (staffContainer == null) return;
        staffContainer.removeAllViews();

        List<StaffRepository.StaffMember> staffList = StaffRepository.getInstance().getStaffMembers(this);
        LayoutInflater inflater = LayoutInflater.from(this);

        for (StaffRepository.StaffMember sm : staffList) {
            View card = inflater.inflate(R.layout.item_staff_card, staffContainer, false);
            TextView tvName = card.findViewById(R.id.tvStaffCardName);
            TextView tvInfo = card.findViewById(R.id.tvStaffCardInfo);
            TextView tvRole = card.findViewById(R.id.tvStaffCardRole);

            tvName.setText(sm.name);
            tvInfo.setText(sm.designation + " • " + sm.phone);
            tvRole.setText(sm.isActive ? "Active" : "Inactive");
            tvRole.setTextColor(sm.isActive ? Color.parseColor("#166534") : Color.parseColor("#991b1b"));

            card.setOnClickListener(v -> {
                Intent intent = new Intent(this, StaffDetailActivity.class);
                intent.putExtra("STAFF_ID", sm.id);
                startActivity(intent);
            });

            card.setOnLongClickListener(v -> {
                showStaffOptionsDialog(sm);
                return true;
            });

            staffContainer.addView(card);
        }
    }

    private void populateRiderList() {
        if (ridersContainer == null) return;
        ridersContainer.removeAllViews();

        List<StaffRepository.DeliveryRider> ridersList = StaffRepository.getInstance().getRiders(this);
        LayoutInflater inflater = LayoutInflater.from(this);

        for (StaffRepository.DeliveryRider r : ridersList) {
            View card = inflater.inflate(R.layout.item_attached_rider, ridersContainer, false);
            TextView tvName = card.findViewById(R.id.tvRiderCardName);
            TextView tvPhone = card.findViewById(R.id.tvRiderCardPhone);
            TextView tvPay = card.findViewById(R.id.tvRiderCardPay);
            TextView tvCash = card.findViewById(R.id.tvRiderCardCashDue);
            MaterialButton btnCollect = card.findViewById(R.id.btnCollectRiderCash);

            tvName.setText(r.name);
            tvPhone.setText("📞 " + r.phone);
            tvPay.setText("• Pay: ₹" + (int) r.payPerOrder + "/order");
            tvCash.setText("₹ " + (int) r.cashInHand);

            if (btnCollect != null) {
                btnCollect.setOnClickListener(v -> {
                    if (r.cashInHand <= 0) {
                        Toast.makeText(this, "No COD cash to collect", Toast.LENGTH_SHORT).show();
                    } else {
                        StaffRepository.getInstance().collectRiderCash(this, r.id);
                        Toast.makeText(this, "Collected ₹" + (int) r.cashInHand + " from " + r.name, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            ridersContainer.addView(card);
        }
    }

    private void showRiderQrDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_rider_qr);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        Button btnClose = dialog.findViewById(R.id.btnCloseQrDialog);
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }

    private void showStaffOptionsDialog(StaffRepository.StaffMember sm) {
        new AlertDialog.Builder(this)
                .setTitle(sm.name)
                .setItems(new String[]{"Edit Staff Details", "Configure Permissions", "Delete Staff"}, (dialog, which) -> {
                    if (which == 0) {
                        Intent intent = new Intent(this, StaffFormActivity.class);
                        intent.putExtra("STAFF_ID", sm.id);
                        startActivity(intent);
                    } else if (which == 1) {
                        showPermissionsDialog(sm);
                    } else if (which == 2) {
                        confirmDeleteStaff(sm);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showPermissionsDialog(StaffRepository.StaffMember sm) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_staff_permissions);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView tvSubtitle = dialog.findViewById(R.id.tvPermissionsSubtitle);
        if (tvSubtitle != null) {
            tvSubtitle.setText("Customize access permissions for: " + sm.name);
        }

        CheckBox cbDashboard = dialog.findViewById(R.id.cbAccessDashboard);
        CheckBox cbTakeOrder = dialog.findViewById(R.id.cbTakeOrder);
        CheckBox cbKds = dialog.findViewById(R.id.cbKds);
        CheckBox cbGenerateBill = dialog.findViewById(R.id.cbGenerateBill);
        CheckBox cbManageMenu = dialog.findViewById(R.id.cbManageMenu);
        CheckBox cbManageRooms = dialog.findViewById(R.id.cbManageRooms);
        CheckBox cbViewAnalytics = dialog.findViewById(R.id.cbViewAnalytics);
        Button btnSave = dialog.findViewById(R.id.btnUpdatePermissions);

        if (cbDashboard != null) cbDashboard.setChecked(sm.canAccessDashboard);
        if (cbTakeOrder != null) cbTakeOrder.setChecked(sm.canTakeOrder);
        if (cbKds != null) cbKds.setChecked(sm.canUseKds);
        if (cbGenerateBill != null) cbGenerateBill.setChecked(sm.canGenerateBill);
        if (cbManageMenu != null) cbManageMenu.setChecked(sm.canManageMenu);
        if (cbManageRooms != null) cbManageRooms.setChecked(sm.canManageRooms);
        if (cbViewAnalytics != null) cbViewAnalytics.setChecked(sm.canViewAnalytics);

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                if (cbDashboard != null) sm.canAccessDashboard = cbDashboard.isChecked();
                if (cbTakeOrder != null) sm.canTakeOrder = cbTakeOrder.isChecked();
                if (cbKds != null) sm.canUseKds = cbKds.isChecked();
                if (cbGenerateBill != null) sm.canGenerateBill = cbGenerateBill.isChecked();
                if (cbManageMenu != null) sm.canManageMenu = cbManageMenu.isChecked();
                if (cbManageRooms != null) sm.canManageRooms = cbManageRooms.isChecked();
                if (cbViewAnalytics != null) sm.canViewAnalytics = cbViewAnalytics.isChecked();

                StaffRepository.getInstance().updateStaffMember(this, sm);
                Toast.makeText(this, "Permissions updated for " + sm.name, Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
        }

        dialog.show();
    }

    private void confirmDeleteStaff(StaffRepository.StaffMember sm) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Staff Member")
                .setMessage("Are you sure you want to delete '" + sm.name + "'? Historical order records will be preserved.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    StaffRepository.getInstance().deleteStaffMember(this, sm.id);
                    Toast.makeText(this, "Staff member deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}