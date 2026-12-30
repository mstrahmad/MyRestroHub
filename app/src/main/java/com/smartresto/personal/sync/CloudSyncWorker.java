package com.smartresto.personal.sync;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.smartresto.personal.database.SmartRestoDatabase;
import com.smartresto.personal.database.entity.SyncQueueEntity;

import java.util.List;

public class CloudSyncWorker extends Worker {

    private static final String TAG = "CloudSyncWorker";
    private static final String CLOUD_BASE_URL = "https://api.smartresto.io/v1/sync/delta";

    public CloudSyncWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Log.i(TAG, "Starting Cloud Sync WorkManager delta synchronization...");

        try {
            SmartRestoDatabase db = SmartRestoDatabase.getInstance(getApplicationContext());
            List<SyncQueueEntity> pendingEntries = db.syncDao().getPendingSyncEntries();

            if (pendingEntries.isEmpty()) {
                Log.i(TAG, "No pending cloud sync entries found.");
                return Result.success();
            }

            for (SyncQueueEntity entry : pendingEntries) {
                boolean synced = syncEntryToCloud(entry);
                if (synced) {
                    db.syncDao().deleteSyncEntry(entry.id);
                    Log.i(TAG, "Successfully synced entry " + entry.id + " (" + entry.entityType + " " + entry.action + ") to Spring Boot Cloud Backend.");
                } else {
                    db.syncDao().updateSyncStatus(entry.id, "FAILED");
                }
            }

            return Result.success();
        } catch (Exception e) {
            Log.e(TAG, "Error executing CloudSyncWorker", e);
            return Result.retry();
        }
    }

    private boolean syncEntryToCloud(SyncQueueEntity entry) {
        try {
            // Simulated Spring Boot REST call with X-Idempotency-Key and X-Tenant-ID headers
            String idempotencyKey = entry.id;
            Log.d(TAG, "REST POST " + CLOUD_BASE_URL + " Headers: [X-Idempotency-Key: " + idempotencyKey + "] Payload: " + entry.payloadJson);
            Thread.sleep(150);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Failed to sync entry to cloud: " + entry.id, e);
            return false;
        }
    }
}