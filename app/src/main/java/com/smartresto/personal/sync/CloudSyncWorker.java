package com.smartresto.personal.sync;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.smartresto.personal.database.SmartRestoDatabase;
import com.smartresto.personal.database.entity.SyncQueueEntity;
import com.smartresto.personal.network.HttpClient;

import org.json.JSONObject;

import java.util.List;

public class CloudSyncWorker extends Worker {

    private static final String TAG = "CloudSyncWorker";
    private static final String SYNC_ENDPOINT = "/v1/sync/delta";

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
                db.syncDao().updateSyncStatus(entry.id, "PROCESSING");
                boolean synced = syncEntryToCloud(entry);

                if (synced) {
                    db.syncDao().deleteSyncEntry(entry.id);
                    Log.i(TAG, "Successfully synced entry " + entry.id + " (" + entry.entityType + " " + entry.action + ") to Spring Boot Cloud Backend.");
                } else {
                    db.syncDao().updateSyncStatus(entry.id, "PENDING");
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
            JSONObject body = new JSONObject();
            body.put("entityType", entry.entityType);
            body.put("entityId", entry.entityId);
            body.put("action", entry.action);
            body.put("createdAtMs", entry.createdAtMs);
            if (entry.payloadJson != null && !entry.payloadJson.isEmpty()) {
                body.put("payload", new JSONObject(entry.payloadJson));
            }

            HttpClient.HttpResponse response = HttpClient.getInstance().postJson(getApplicationContext(), SYNC_ENDPOINT, body);

            return response != null && (response.statusCode >= 200 && response.statusCode < 300);
        } catch (Exception e) {
            Log.e(TAG, "Failed to sync entry to cloud: " + entry.id, e);
            return false;
        }
    }
}