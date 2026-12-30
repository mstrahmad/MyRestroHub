package com.smartresto.personal;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.smartresto.personal.database.JsonToRoomMigrator;
import com.smartresto.personal.database.SmartRestoDatabase;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class BackupRestoreEngine {

    private static final String TAG = "BackupRestoreEngine";
    private static final long MAX_ZIP_ENTRY_SIZE = 10 * 1024 * 1024; // 10 MB per entry
    private static final long MAX_TOTAL_UNCOMPRESSED_SIZE = 50 * 1024 * 1024; // 50 MB total

    public static final String[] REPOSITORY_FILES = new String[]{
            "order_store.json",
            "finance_store.json",
            "inventory_store.json",
            "staff_store.json",
            "room_store.json",
            "table_store.json",
            "settings_store.json",
            "menu_store.json"
    };

    public static String calculateSHA256(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(data);
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) sb.append('0');
                sb.append(hex);
            }
            return sb.toString();
        } catch (Exception e) {
            Log.e(TAG, "SHA256 calculation error", e);
            return "";
        }
    }

    public static boolean exportBackupToUri(Context context, Uri targetUri) {
        try (OutputStream os = context.getContentResolver().openOutputStream(targetUri);
             ZipOutputStream zos = new ZipOutputStream(os)) {

            JSONObject manifest = new JSONObject();
            manifest.put("backupVersion", 1);
            manifest.put("applicationId", context.getPackageName());
            manifest.put("appVersion", "1.0.0");
            manifest.put("timestampMs", System.currentTimeMillis());
            manifest.put("dateStr", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));

            JSONArray filesArray = new JSONArray();

            for (String fileName : REPOSITORY_FILES) {
                File file = new File(context.getFilesDir(), fileName);
                byte[] contentBytes = new byte[0];

                if (file.exists()) {
                    String str = AtomicFileUtil.readString(file);
                    if (str != null) {
                        contentBytes = str.getBytes(StandardCharsets.UTF_8);
                    }
                }

                JSONObject fileObj = new JSONObject();
                fileObj.put("fileName", fileName);
                fileObj.put("fileSize", contentBytes.length);
                fileObj.put("sha256", calculateSHA256(contentBytes));
                filesArray.put(fileObj);

                // Add to ZIP under data/
                ZipEntry entry = new ZipEntry("data/" + fileName);
                zos.putNextEntry(entry);
                zos.write(contentBytes);
                zos.closeEntry();
            }

            manifest.put("files", filesArray);

            // Add manifest to ZIP root
            ZipEntry manifestEntry = new ZipEntry("backup_manifest.json");
            zos.putNextEntry(manifestEntry);
            zos.write(manifest.toString(2).getBytes(StandardCharsets.UTF_8));
            zos.closeEntry();

            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error exporting backup", e);
            return false;
        }
    }

    public static boolean restoreBackupFromUri(Context context, Uri sourceUri) throws Exception {
        Map<String, byte[]> backupFiles = new HashMap<>();
        String manifestJson = null;
        long totalUncompressedSize = 0;

        // Step 1: Read ZIP contents safely
        try (InputStream is = context.getContentResolver().openInputStream(sourceUri);
             ZipInputStream zis = new ZipInputStream(is)) {

            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                String entryName = entry.getName();

                // Path traversal protection
                if (entryName.contains("..") || entryName.startsWith("/")) {
                    throw new SecurityException("Unsafe zip entry path: " + entryName);
                }

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buffer = new byte[2048];
                int count;
                long entryBytesRead = 0;

                while ((count = zis.read(buffer)) != -1) {
                    entryBytesRead += count;
                    totalUncompressedSize += count;

                    if (entryBytesRead > MAX_ZIP_ENTRY_SIZE) {
                        throw new IllegalArgumentException("ZIP entry exceeds maximum allowed size: " + entryName);
                    }
                    if (totalUncompressedSize > MAX_TOTAL_UNCOMPRESSED_SIZE) {
                        throw new IllegalArgumentException("ZIP archive total uncompressed size limit exceeded.");
                    }
                    baos.write(buffer, 0, count);
                }
                byte[] bytes = baos.toByteArray();

                if ("backup_manifest.json".equals(entryName)) {
                    manifestJson = new String(bytes, StandardCharsets.UTF_8);
                } else if (entryName.startsWith("data/")) {
                    String fileName = entryName.substring("data/".length());
                    if (backupFiles.containsKey(fileName)) {
                        throw new IllegalArgumentException("Duplicate ZIP entry found: " + fileName);
                    }
                    backupFiles.put(fileName, bytes);
                }
                zis.closeEntry();
            }
        }

        if (manifestJson == null) {
            throw new IllegalArgumentException("Invalid backup: missing backup_manifest.json");
        }

        JSONObject manifest = new JSONObject(manifestJson);
        int backupVer = manifest.optInt("backupVersion", 0);
        if (backupVer != 1) {
            throw new IllegalArgumentException("Unsupported backup version: " + backupVer);
        }

        String appId = manifest.optString("applicationId", "");
        if (!context.getPackageName().equalsIgnoreCase(appId)) {
            throw new IllegalArgumentException("Backup belongs to another app: " + appId);
        }

        // Strict 8-file validation
        for (String expectedFile : REPOSITORY_FILES) {
            if (!backupFiles.containsKey(expectedFile)) {
                throw new IllegalArgumentException("Missing mandatory repository file in backup: " + expectedFile);
            }
        }

        JSONArray filesArray = manifest.optJSONArray("files");
        if (filesArray != null) {
            for (int i = 0; i < filesArray.length(); i++) {
                JSONObject fileObj = filesArray.getJSONObject(i);
                String fileName = fileObj.optString("fileName");
                String expectedHash = fileObj.optString("sha256");
                long declaredSize = fileObj.optLong("fileSize", -1);

                byte[] data = backupFiles.get(fileName);
                if (data != null) {
                    if (declaredSize >= 0 && data.length != declaredSize) {
                        throw new IllegalArgumentException("File size mismatch for " + fileName + ": expected " + declaredSize + ", actual " + data.length);
                    }

                    if (!expectedHash.isEmpty()) {
                        String actualHash = calculateSHA256(data);
                        if (!expectedHash.equalsIgnoreCase(actualHash)) {
                            throw new IllegalArgumentException("Checksum mismatch for " + fileName);
                        }
                    }

                    // Validate JSON formatting
                    try {
                        new JSONObject(new String(data, StandardCharsets.UTF_8));
                    } catch (Exception jsonEx) {
                        throw new IllegalArgumentException("Malformed JSON content in " + fileName, jsonEx);
                    }
                }
            }
        }

        // Step 2: Create safety backup of existing files
        File safetyDir = new File(context.getCacheDir(), "safety_backup");
        if (!safetyDir.exists()) safetyDir.mkdirs();

        Map<String, String> safetyMap = new HashMap<>();
        for (String fileName : REPOSITORY_FILES) {
            File f = new File(context.getFilesDir(), fileName);
            if (f.exists()) {
                String str = AtomicFileUtil.readString(f);
                if (str != null) {
                    safetyMap.put(fileName, str);
                }
            }
        }

        // Step 3: Perform atomic restore
        try {
            for (String fileName : REPOSITORY_FILES) {
                byte[] data = backupFiles.get(fileName);
                File targetFile = new File(context.getFilesDir(), fileName);
                if (data != null && data.length > 0) {
                    String content = new String(data, StandardCharsets.UTF_8);
                    AtomicFileUtil.writeString(targetFile, content);
                }
            }

            // Clear existing Room DB tables transactionally
            SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
            db.clearAllTables();

            // Reset Room Migration flag so Room DB re-populates transactionally from restored backup
            context.getSharedPreferences("smartresto_migration_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("room_migration_v1_done", false)
                    .apply();

            JsonToRoomMigrator.migrateIfNecessary(context);

            return true;
        } catch (Exception e) {
            Log.e(TAG, "Restore failed, executing automatic safety rollback", e);
            // Safety Rollback
            for (Map.Entry<String, String> entry : safetyMap.entrySet()) {
                File targetFile = new File(context.getFilesDir(), entry.getKey());
                AtomicFileUtil.writeString(targetFile, entry.getValue());
            }

            try {
                SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
                db.clearAllTables();
                context.getSharedPreferences("smartresto_migration_prefs", Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean("room_migration_v1_done", false)
                        .apply();
                JsonToRoomMigrator.migrateIfNecessary(context);
            } catch (Exception rollbackEx) {
                Log.e(TAG, "Secondary rollback exception", rollbackEx);
            }

            throw e;
        }
    }
}