package com.smartresto.personal.security;

import android.content.Context;
import android.content.SharedPreferences;

public class SecureStorageManager {

    private static final String PREF_NAME = "smartresto_sec_prefs";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_TENANT_ID = "tenant_id";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_DEVICE_ID = "device_id";
    private static final String KEY_DEVICE_NAME = "device_name";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_LAST_LOGIN_MS = "last_login_ms";

    private static SecureStorageManager instance;
    private final SharedPreferences prefs;

    private SecureStorageManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SecureStorageManager getInstance(Context context) {
        if (instance == null) {
            instance = new SecureStorageManager(context);
        }
        return instance;
    }

    public synchronized void saveAuthSession(String token, String tenantId, String userRole) {
        if (token == null || token.trim().isEmpty() || tenantId == null || tenantId.trim().isEmpty()) {
            return;
        }
        prefs.edit()
                .putString(KEY_ACCESS_TOKEN, token.trim())
                .putString(KEY_TENANT_ID, tenantId.trim())
                .putString(KEY_USER_ROLE, userRole != null ? userRole.trim() : "RESTAURANT_OWNER")
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putLong(KEY_LAST_LOGIN_MS, System.currentTimeMillis())
                .apply();
    }

    public synchronized void saveDevicePairing(String deviceId, String deviceName) {
        prefs.edit()
                .putString(KEY_DEVICE_ID, deviceId != null ? deviceId.trim() : "")
                .putString(KEY_DEVICE_NAME, deviceName != null ? deviceName.trim() : "POS Terminal 1")
                .apply();
    }

    public synchronized String getAccessToken() {
        return prefs.getString(KEY_ACCESS_TOKEN, null);
    }

    public synchronized String getTenantId() {
        return prefs.getString(KEY_TENANT_ID, null);
    }

    public synchronized String getUserRole() {
        return prefs.getString(KEY_USER_ROLE, "RESTAURANT_OWNER");
    }

    public synchronized String getDeviceId() {
        return prefs.getString(KEY_DEVICE_ID, null);
    }

    public synchronized String getDeviceName() {
        return prefs.getString(KEY_DEVICE_NAME, "POS Terminal 1");
    }

    public synchronized boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false) && getAccessToken() != null;
    }

    public synchronized void clearSession() {
        prefs.edit()
                .remove(KEY_ACCESS_TOKEN)
                .remove(KEY_TENANT_ID)
                .remove(KEY_USER_ROLE)
                .putBoolean(KEY_IS_LOGGED_IN, false)
                .apply();
    }
}