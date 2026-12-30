package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "staff_members")
public class StaffMemberEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String name = "";
    public String phone = "";
    public String role = "Waiter";
    public double monthlySalary;
    public String pinCode = "1234";
    public boolean isActive = true;

    // Permissions
    public boolean canAccessDashboard = true;
    public boolean canTakeOrder = true;
    public boolean canUseKds = true;
    public boolean canGenerateBill = false;
    public boolean canManageMenu = false;
    public boolean canManageRooms = false;
    public boolean canViewAnalytics = false;

    public StaffMemberEntity(@NonNull String id, String name, String phone, String role, double monthlySalary) {
        this.id = id;
        this.name = name != null ? name : "";
        this.phone = phone != null ? phone : "";
        this.role = role != null ? role : "Waiter";
        this.monthlySalary = monthlySalary;
    }
}