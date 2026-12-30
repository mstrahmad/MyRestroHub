package com.smartresto.personal.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartresto.personal.database.entity.EventEntity;
import com.smartresto.personal.database.entity.RoomEntity;
import com.smartresto.personal.database.entity.TableEntity;

import java.util.List;

@Dao
public interface RoomTableDao {
    @Query("SELECT * FROM tables ORDER BY tableName ASC")
    List<TableEntity> getAllTables();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertTable(TableEntity table);

    @Query("DELETE FROM tables WHERE id = :tableId")
    void deleteTableById(String tableId);

    @Query("SELECT * FROM hotel_rooms ORDER BY roomNumber ASC")
    List<RoomEntity> getAllRooms();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertRoom(RoomEntity room);

    @Query("DELETE FROM hotel_rooms WHERE id = :roomId")
    void deleteRoomById(String roomId);

    @Query("SELECT * FROM banquet_events ORDER BY eventDate DESC")
    List<EventEntity> getAllEvents();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertEvent(EventEntity event);
}