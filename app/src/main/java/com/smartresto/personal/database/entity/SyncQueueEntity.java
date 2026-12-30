package com.smartresto.personal.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "sync_queue")
public class SyncQueueEntity {
    @PrimaryKey
    @NonNull
    public String id = "";
    public String entityType = "";
    public String entityId = "";
    public String action = "CREATE"; // CREATE, UPDATE, DELETE
    public String payloadJson = "";
    public long createdAtMs;
    public int retryCount;
    public String status = "PENDING"; // PENDING, SYNCED, FAILED

    public SyncQueueEntity(@NonNull String id, String entityType, String entityId, String action, String payloadJson) {
        this.id = id;
        this.entityType = entityType != null ? entityType : "";
        this.entityId = entityId != null ? entityId : "";
        this.action = action != null ? action : "CREATE";
        this.payloadJson = payloadJson != null ? payloadJson : "";
        this.createdAtMs = System.currentTimeMillis();
        this.retryCount = 0;
        this.status = "PENDING";
    }
}