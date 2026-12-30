package com.smartresto.personal.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.smartresto.personal.database.entity.SyncQueueEntity;

import java.util.List;

@Dao
public interface SyncDao {
    @Query("SELECT * FROM sync_queue WHERE status = 'PENDING' ORDER BY createdAtMs ASC")
    List<SyncQueueEntity> getPendingSyncEntries();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertSyncEntry(SyncQueueEntity entry);

    @Query("UPDATE sync_queue SET status = :status, retryCount = retryCount + 1 WHERE id = :id")
    void updateSyncStatus(String id, String status);

    @Query("DELETE FROM sync_queue WHERE id = :id")
    void deleteSyncEntry(String id);
}