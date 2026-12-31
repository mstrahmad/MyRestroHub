package com.smartresto.personal.security;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.smartresto.personal.network.HttpClient;

import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SessionManager {

    private static final String TAG = "SessionManager";
    private static SessionManager instance;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface AuthCallback {
        void onSuccess(String tenantId, String userRole);
        void onError(String errorMessage);
    }

    public interface DevicePairingCallback {
        void onSuccess(String deviceId, String deviceName);
        void onError(String errorMessage);
    }

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public boolean isLoggedIn(Context context) {
        return SecureStorageManager.getInstance(context).isLoggedIn();
    }

    public String getAccessToken(Context context) {
        return SecureStorageManager.getInstance(context).getAccessToken();
    }

    public String getTenantId(Context context) {
        return SecureStorageManager.getInstance(context).getTenantId();
    }

    public String getUserRole(Context context) {
        return SecureStorageManager.getInstance(context).getUserRole();
    }

    public void login(Context context, String username, String password, AuthCallback callback) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            if (callback != null) callback.onError("Username and password are required.");
            return;
        }

        executor.execute(() -> {
            try {
                JSONObject payload = new JSONObject();
                payload.put("username", username.trim());
                payload.put("password", password.trim());

                HttpClient.HttpResponse response = HttpClient.getInstance().postJson(context, "/v1/auth/login", payload);

                if (response.jsonBody != null) {
                    String token = response.jsonBody.optString("accessToken", "");
                    String tenantId = response.jsonBody.optString("tenantId", "");
                    String role = response.jsonBody.optString("userRole", "RESTAURANT_OWNER");

                    if (token.isEmpty() || tenantId.isEmpty()) {
                        postError(callback, "Invalid response: missing authentication token or tenant ID.");
                        return;
                    }

                    SecureStorageManager.getInstance(context).saveAuthSession(token, tenantId, role);
                    postSuccess(callback, tenantId, role);
                } else {
                    postError(callback, "Authentication failed: Empty server response.");
                }
            } catch (HttpClient.HttpException httpEx) {
                if (httpEx.statusCode == 401) {
                    postError(callback, "Invalid username or password.");
                } else if (httpEx.statusCode == 403) {
                    postError(callback, "Account suspended or unauthorized.");
                } else {
                    postError(callback, "Server error: " + httpEx.getMessage());
                }
            } catch (Exception e) {
                Log.e(TAG, "Login failed", e);
                postError(callback, "Network failure: " + e.getMessage());
            }
        });
    }

    public void pairDevice(Context context, String deviceName, DevicePairingCallback callback) {
        executor.execute(() -> {
            try {
                JSONObject payload = new JSONObject();
                payload.put("deviceName", deviceName != null ? deviceName : "POS Terminal 1");

                HttpClient.HttpResponse response = HttpClient.getInstance().postJson(context, "/v1/auth/pair-device", payload);

                if (response.jsonBody != null) {
                    String deviceId = response.jsonBody.optString("deviceId", "");
                    String devName = response.jsonBody.optString("deviceName", deviceName);

                    SecureStorageManager.getInstance(context).saveDevicePairing(deviceId, devName);

                    mainHandler.post(() -> {
                        if (callback != null) callback.onSuccess(deviceId, devName);
                    });
                } else {
                    mainHandler.post(() -> {
                        if (callback != null) callback.onError("Device pairing failed.");
                    });
                }
            } catch (Exception e) {
                Log.e(TAG, "Device pairing error", e);
                mainHandler.post(() -> {
                    if (callback != null) callback.onError("Pairing error: " + e.getMessage());
                });
            }
        });
    }

    public void logout(Context context) {
        SecureStorageManager.getInstance(context).clearSession();
        Log.i(TAG, "User logged out cleanly. Local Room database and sync queue preserved.");
    }

    private void postSuccess(AuthCallback callback, String tenantId, String userRole) {
        mainHandler.post(() -> {
            if (callback != null) callback.onSuccess(tenantId, userRole);
        });
    }

    private void postError(AuthCallback callback, String message) {
        mainHandler.post(() -> {
            if (callback != null) callback.onError(message);
        });
    }
}