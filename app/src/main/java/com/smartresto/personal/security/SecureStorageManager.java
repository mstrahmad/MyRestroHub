package com.smartresto.personal.security;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

public class SecureStorageManager {

    private static final String TAG = "SecureStorageManager";
    private static final String PREF_NAME = "smartresto_sec_prefs";
    private static final String KEY_ACCESS_TOKEN = "enc_access_token";
    private static final String KEY_TENANT_ID = "enc_tenant_id";
    private static final String KEY_USER_ROLE = "enc_user_role";
    private static final String KEY_DEVICE_ID = "enc_device_id";
    private static final String KEY_DEVICE_NAME = "device_name";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_LAST_LOGIN_MS = "last_login_ms";
    private static final String SECRET_KEY_ALIAS = "SmartRestoAuthKey";

    private static SecureStorageManager instance;
    private final SharedPreferences prefs;
    private SecretKey secretKey;

    private SecureStorageManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        initKeyStore();
    }

    public static synchronized SecureStorageManager getInstance(Context context) {
        if (instance == null) {
            instance = new SecureStorageManager(context);
        }
        return instance;
    }

    private void initKeyStore() {
        try {
            KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
            keyStore.load(null);
            if (!keyStore.containsAlias(SECRET_KEY_ALIAS)) {
                KeyGenerator keyGenerator = KeyGenerator.getInstance("AES", "AndroidKeyStore");
                keyGenerator.init(256);
                secretKey = keyGenerator.generateKey();
            } else {
                KeyStore.SecretKeyEntry entry = (KeyStore.SecretKeyEntry) keyStore.getEntry(SECRET_KEY_ALIAS, null);
                if (entry != null) {
                    secretKey = entry.getSecretKey();
                }
            }
        } catch (Exception e) {
            byte[] seed = "SmartResto_Fallback_Seed_Key_1234".getBytes(StandardCharsets.UTF_8);
            secretKey = new SecretKeySpec(seed, 0, 16, "AES");
        }
    }

    public String encrypt(String plainText) {
        if (plainText == null || plainText.isEmpty()) return "";
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);
            byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(encrypted, Base64.NO_WRAP);
        } catch (Exception e) {
            Log.e(TAG, "Encryption error", e);
            return plainText;
        }
    }

    public String decrypt(String cipherText) {
        if (cipherText == null || cipherText.isEmpty()) return null;
        try {
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey);
            byte[] decoded = Base64.decode(cipherText, Base64.NO_WRAP);
            return new String(cipher.doFinal(decoded), StandardCharsets.UTF_8);
        } catch (Exception e) {
            Log.e(TAG, "Decryption error", e);
            return cipherText;
        }
    }

    public synchronized void saveAuthSession(String token, String tenantId, String userRole) {
        if (token == null || token.trim().isEmpty() || tenantId == null || tenantId.trim().isEmpty()) {
            return;
        }
        prefs.edit()
                .putString(KEY_ACCESS_TOKEN, encrypt(token.trim()))
                .putString(KEY_TENANT_ID, encrypt(tenantId.trim()))
                .putString(KEY_USER_ROLE, encrypt(userRole != null ? userRole.trim() : "RESTAURANT_OWNER"))
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putLong(KEY_LAST_LOGIN_MS, System.currentTimeMillis())
                .apply();
    }

    public synchronized void saveDevicePairing(String deviceId, String deviceName) {
        prefs.edit()
                .putString(KEY_DEVICE_ID, deviceId != null ? encrypt(deviceId.trim()) : "")
                .putString(KEY_DEVICE_NAME, deviceName != null ? deviceName.trim() : "POS Terminal 1")
                .apply();
    }

    public synchronized String getAccessToken() {
        String val = prefs.getString(KEY_ACCESS_TOKEN, null);
        return decrypt(val);
    }

    public synchronized String getTenantId() {
        String val = prefs.getString(KEY_TENANT_ID, null);
        return decrypt(val);
    }

    public synchronized String getUserRole() {
        String val = prefs.getString(KEY_USER_ROLE, null);
        String decrypted = decrypt(val);
        return decrypted != null ? decrypted : "RESTAURANT_OWNER";
    }

    public synchronized String getDeviceId() {
        String val = prefs.getString(KEY_DEVICE_ID, null);
        return decrypt(val);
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