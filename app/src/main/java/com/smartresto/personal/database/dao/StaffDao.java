package com.smartresto.personal.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartresto.personal.database.entity.DeliveryRiderEntity;
import com.smartresto.personal.database.entity.StaffAttendanceEntity;
import com.smartresto.personal.database.entity.StaffMemberEntity;
import com.smartresto.personal.database.entity.StaffTransactionEntity;

import java.util.List;

@Dao
public interface StaffDao {
    @Query("SELECT * FROM staff_members ORDER BY name ASC")
    List<StaffMemberEntity> getAllStaffMembers();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertStaffMember(StaffMemberEntity staff);

    @Query("SELECT * FROM staff_attendance WHERE staffId = :staffId")
    List<StaffAttendanceEntity> getAttendanceForStaff(String staffId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAttendance(StaffAttendanceEntity attendance);

    @Query("SELECT * FROM staff_transactions WHERE staffId = :staffId ORDER BY dateStr DESC")
    List<StaffTransactionEntity> getTransactionsForStaff(String staffId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertStaffTransaction(StaffTransactionEntity transaction);

    @Query("SELECT * FROM delivery_riders ORDER BY name ASC")
    List<DeliveryRiderEntity> getAllRiders();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertRider(DeliveryRiderEntity rider);
}