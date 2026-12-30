package com.smartresto.personal;

import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RoomManagementActivity extends AppCompatActivity implements RoomRepository.OnRoomChangeListener, TableRepository.OnTableChangeListener {

    private ImageButton btnBackRoom;
    private ImageButton btnRoomMenu;
    private LinearLayout layoutFloorChips;
    private RecyclerView rvRooms;
    private TextView tvNoRooms;
    private FloatingActionButton btnAddRoom;

    private RoomAdapter roomAdapter;
    private List<RoomRepository.RoomItem> allRoomsList = new ArrayList<>();
    private List<RoomRepository.RoomItem> filteredRoomsList = new ArrayList<>();
    private List<String> floorsList = new ArrayList<>();

    private String selectedFloor = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_management);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupListeners();
        setupRecyclerView();

        RoomRepository.getInstance().registerListener(this);
        TableRepository.getInstance().registerListener(this);
        refreshData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        RoomRepository.getInstance().unregisterListener(this);
        TableRepository.getInstance().unregisterListener(this);
    }

    @Override
    public void onRoomsChanged() {
        runOnUiThread(this::refreshData);
    }

    @Override
    public void onTablesChanged() {
        // Table updates notification
    }

    private void initViews() {
        btnBackRoom = findViewById(R.id.btnBackRoom);
        btnRoomMenu = findViewById(R.id.btnRoomMenu);
        layoutFloorChips = findViewById(R.id.layoutFloorChips);
        rvRooms = findViewById(R.id.rvRooms);
        tvNoRooms = findViewById(R.id.tvNoRooms);
        btnAddRoom = findViewById(R.id.btnAddRoom);
    }

    private void setupListeners() {
        if (btnBackRoom != null) {
            btnBackRoom.setOnClickListener(v -> finish());
        }

        if (btnRoomMenu != null) {
            btnRoomMenu.setOnClickListener(v -> showOptionsMenu());
        }

        if (btnAddRoom != null) {
            btnAddRoom.setOnClickListener(v -> showAddRoomDialog());
        }
    }

    private void setupRecyclerView() {
        roomAdapter = new RoomAdapter(filteredRoomsList, new RoomAdapter.OnRoomClickListener() {
            @Override
            public void onRoomClick(RoomRepository.RoomItem room) {
                String st = room.status != null ? room.status.toUpperCase(Locale.ROOT) : "AVAILABLE";
                if ("OCCUPIED".equals(st)) {
                    showCheckOutDialog(room);
                } else if ("AVAILABLE".equals(st)) {
                    showCheckInDialog(room);
                } else {
                    showRoomStatusOptions(room);
                }
            }

            @Override
            public void onRoomLongClick(RoomRepository.RoomItem room) {
                showRoomOptionsDialog(room);
            }
        });

        rvRooms.setLayoutManager(new GridLayoutManager(this, 2));
        rvRooms.setAdapter(roomAdapter);
    }

    private void refreshData() {
        allRoomsList = RoomRepository.getInstance().getRooms(this);
        floorsList = RoomRepository.getInstance().getFloors(this);
        populateFloorChips();
        applyFloorFilter();
    }

    private void populateFloorChips() {
        if (layoutFloorChips == null) return;
        layoutFloorChips.removeAllViews();

        for (String floor : floorsList) {
            TextView chip = new TextView(this);
            chip.setText(floor);
            chip.setTextSize(13f);
            chip.setPadding(28, 14, 28, 14);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            lp.setMargins(0, 0, 12, 0);
            chip.setLayoutParams(lp);

            if (floor.equalsIgnoreCase(selectedFloor)) {
                chip.setBackgroundResource(R.drawable.bg_pos_save_button);
                chip.setTextColor(Color.WHITE);
            } else {
                chip.setBackgroundResource(R.drawable.bg_pos_search_input);
                chip.setTextColor(Color.parseColor("#475569"));
            }

            chip.setOnClickListener(v -> {
                selectedFloor = floor;
                populateFloorChips();
                applyFloorFilter();
            });

            layoutFloorChips.addView(chip);
        }
    }

    private void applyFloorFilter() {
        filteredRoomsList.clear();
        for (RoomRepository.RoomItem room : allRoomsList) {
            if ("All".equalsIgnoreCase(selectedFloor) || room.floor.equalsIgnoreCase(selectedFloor)) {
                filteredRoomsList.add(room);
            }
        }

        if (roomAdapter != null) {
            roomAdapter.updateRooms(filteredRoomsList);
        }

        if (tvNoRooms != null && rvRooms != null) {
            if (filteredRoomsList.isEmpty()) {
                tvNoRooms.setVisibility(View.VISIBLE);
                rvRooms.setVisibility(View.GONE);
            } else {
                tvNoRooms.setVisibility(View.GONE);
                rvRooms.setVisibility(View.VISIBLE);
            }
        }
    }

    private void showOptionsMenu() {
        new AlertDialog.Builder(this)
                .setTitle("Management Options")
                .setItems(new String[]{"Add Restaurant Table", "Add Hotel Room"}, (dialog, which) -> {
                    if (which == 0) {
                        showAddTableDialog();
                    } else {
                        showAddRoomDialog();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAddRoomDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_room);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        EditText etRoomNo = dialog.findViewById(R.id.etNewRoomNo);
        EditText etFloor = dialog.findViewById(R.id.etNewRoomFloor);
        EditText etType = dialog.findViewById(R.id.etNewRoomType);
        EditText etPrice = dialog.findViewById(R.id.etNewRoomPrice);
        Button btnSave = dialog.findViewById(R.id.btnSaveNewRoom);
        Button btnCancel = dialog.findViewById(R.id.btnCancelAddRoom);

        btnSave.setOnClickListener(v -> {
            String roomNo = etRoomNo.getText() != null ? etRoomNo.getText().toString().trim() : "";
            String floor = etFloor.getText() != null ? etFloor.getText().toString().trim() : "Ground Floor";
            String type = etType.getText() != null ? etType.getText().toString().trim() : "Deluxe AC";
            String priceStr = etPrice.getText() != null ? etPrice.getText().toString().trim() : "1200";

            if (roomNo.isEmpty()) {
                etRoomNo.setError("Room number required!");
                return;
            }

            double price = 1200.0;
            try { price = Double.parseDouble(priceStr); } catch (Exception unused) {}

            RoomRepository.RoomItem newRoom = new RoomRepository.RoomItem(null, "Room " + roomNo, floor, type, price);
            RoomRepository.getInstance().addRoom(this, newRoom);
            Toast.makeText(this, "Room " + roomNo + " added!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }

    private void showAddTableDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_edit_table);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        EditText etTableName = dialog.findViewById(R.id.etTableName);
        EditText etTableCapacity = dialog.findViewById(R.id.etTableCapacity);
        Button btnSave = dialog.findViewById(R.id.btnSaveTable);
        Button btnCancel = dialog.findViewById(R.id.btnCancelTable);

        btnSave.setOnClickListener(v -> {
            String name = etTableName.getText() != null ? etTableName.getText().toString().trim() : "";
            String capStr = etTableCapacity.getText() != null ? etTableCapacity.getText().toString().trim() : "4";

            if (name.isEmpty()) {
                etTableName.setError("Table name required!");
                return;
            }

            int capacity = 4;
            try { capacity = Integer.parseInt(capStr); } catch (Exception unused) {}

            TableRepository.getInstance().addTable(this, name, capacity);
            Toast.makeText(this, "Table '" + name + "' added!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }

    private void showCheckInDialog(RoomRepository.RoomItem room) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_room_checkin);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView tvRoomInfo = dialog.findViewById(R.id.tvCheckInRoomInfo);
        EditText etGuestName = dialog.findViewById(R.id.etGuestName);
        EditText etGuestPhone = dialog.findViewById(R.id.etGuestPhone);
        EditText etStayDuration = dialog.findViewById(R.id.etStayDuration);
        EditText etRoomRate = dialog.findViewById(R.id.etRoomRate);
        EditText etAdvanceAmount = dialog.findViewById(R.id.etAdvanceAmount);
        Button btnConfirm = dialog.findViewById(R.id.btnConfirmCheckIn);
        Button btnCancel = dialog.findViewById(R.id.btnCancelCheckIn);

        if (tvRoomInfo != null) {
            tvRoomInfo.setText(room.roomNumber + " (" + room.roomType + ")");
        }
        if (etRoomRate != null) {
            etRoomRate.setText(String.valueOf((int) room.pricePerNight));
        }

        btnConfirm.setOnClickListener(v -> {
            String name = etGuestName.getText() != null ? etGuestName.getText().toString().trim() : "";
            String phone = etGuestPhone.getText() != null ? etGuestPhone.getText().toString().trim() : "";
            String stayStr = etStayDuration.getText() != null ? etStayDuration.getText().toString().trim() : "1";
            String advanceStr = etAdvanceAmount.getText() != null ? etAdvanceAmount.getText().toString().trim() : "0";

            if (name.isEmpty()) {
                etGuestName.setError("Guest name required!");
                return;
            }

            int days = 1;
            double advance = 0.0;
            try { days = Integer.parseInt(stayStr); } catch (Exception unused) {}
            try { advance = Double.parseDouble(advanceStr); } catch (Exception unused) {}

            RoomRepository.getInstance().checkInGuest(this, room.id, name, phone, days, advance);
            Toast.makeText(this, "Checked in " + name + " to " + room.roomNumber, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> dialog.dismiss());
        }

        dialog.show();
    }

    private void showCheckOutDialog(RoomRepository.RoomItem room) {
        new AlertDialog.Builder(this)
                .setTitle("Check-Out: " + room.roomNumber)
                .setMessage("Guest: " + room.guestName + "\nPhone: " + room.guestPhone + "\nStay: " + room.stayDays + " Days\nDaily Rate: ₹ " + room.pricePerNight + "\nAdvance Paid: ₹ " + room.advanceAmount)
                .setPositiveButton("Confirm Check-Out", (dialog, which) -> {
                    RoomRepository.getInstance().checkOutGuest(this, room.id);
                    Toast.makeText(this, room.roomNumber + " Checked Out & Available", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showRoomStatusOptions(RoomRepository.RoomItem room) {
        String[] statuses = new String[]{"Set Available", "Set Reserved", "Set Occupied", "Set Cleaning"};
        new AlertDialog.Builder(this)
                .setTitle(room.roomNumber + " Status")
                .setItems(statuses, (dialog, which) -> {
                    String newStatus = "AVAILABLE";
                    if (which == 1) newStatus = "RESERVED";
                    else if (which == 2) newStatus = "OCCUPIED";
                    else if (which == 3) newStatus = "CLEANING";

                    RoomRepository.getInstance().updateRoomStatus(this, room.id, newStatus);
                    Toast.makeText(this, room.roomNumber + " status updated to " + newStatus, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showRoomOptionsDialog(RoomRepository.RoomItem room) {
        new AlertDialog.Builder(this)
                .setTitle(room.roomNumber)
                .setItems(new String[]{"Change Status", "Delete Room"}, (dialog, which) -> {
                    if (which == 0) {
                        showRoomStatusOptions(room);
                    } else {
                        boolean deleted = RoomRepository.getInstance().deleteRoom(this, room.id);
                        if (deleted) {
                            Toast.makeText(this, room.roomNumber + " deleted", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}