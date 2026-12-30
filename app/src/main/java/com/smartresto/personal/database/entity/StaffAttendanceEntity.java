package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "staff_attendance")
public class StaffAttendanceEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String staffId = "";
    public String dateStr = "";
    public String status = "PRESENT";

    public StaffAttendanceEntity(@NonNull String id, String staffId, String dateStr, String status) {
        this.id = id;
        this.staffId = staffId != null ? staffId : "";
        this.dateStr = dateStr != null ? dateStr : "";
        this.status = status != null ? status : "PRESENT";
    }
}