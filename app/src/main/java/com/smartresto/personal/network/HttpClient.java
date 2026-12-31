package com.smartresto.personal.network;

import android.content.Context;
import android.util.Log;

import com.smartresto.personal.security.SecureStorageManager;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class HttpClient {

    private static final String TAG = "HttpClient";
    private static HttpClient instance;

    private String baseUrl = "https://api.smartresto.io";
    private int connectTimeoutMs = 10000;
    private int readTimeoutMs = 15000;

    public static class HttpResponse {
        public int statusCode;
        public JSONObject jsonBody;
        public String rawBody;

        public HttpResponse(int statusCode, JSONObject jsonBody, String rawBody) {
            this.statusCode = statusCode;
            this.jsonBody = jsonBody;
            this.rawBody = rawBody != null ? rawBody : "";
        }
    }

    public static class HttpException extends Exception {
        public int statusCode;

        public HttpException(int statusCode, String message) {
            super(message);
            this.statusCode = statusCode;
        }
    }

    private HttpClient() {}

    public static synchronized HttpClient getInstance() {
        if (instance == null) {
            instance = new HttpClient();
        }
        return instance;
    }

    public void setBaseUrl(String baseUrl) {
        if (baseUrl != null && !baseUrl.trim().isEmpty()) {
            this.baseUrl = baseUrl.trim();
        }
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public HttpResponse postJson(Context context, String endpoint, JSONObject payload) throws Exception {
        String fullUrl = baseUrl + (endpoint.startsWith("/") ? endpoint : "/" + endpoint);
        URL url = new URL(fullUrl);

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(connectTimeoutMs);
        conn.setReadTimeout(readTimeoutMs);
        conn.setDoInput(true);
        conn.setDoOutput(true);

        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Accept", "application/json");

        if (context != null) {
            SecureStorageManager sec = SecureStorageManager.getInstance(context);
            String token = sec.getAccessToken();
            String tenantId = sec.getTenantId();

            if (token != null && !token.isEmpty()) {
                conn.setRequestProperty("Authorization", "Bearer " + token);
            }
            if (tenantId != null && !tenantId.isEmpty()) {
                conn.setRequestProperty("X-Tenant-ID", tenantId);
            }
        }

        if (payload != null) {
            byte[] bodyBytes = payload.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(bodyBytes);
                os.flush();
            }
        }

        int responseCode = conn.getResponseCode();
        InputStream is = (responseCode >= 200 && responseCode < 300) ? conn.getInputStream() : conn.getErrorStream();

        StringBuilder sb = new StringBuilder();
        if (is != null) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
            }
        }

        String rawResponse = sb.toString();
        JSONObject jsonResp = null;
        if (!rawResponse.trim().isEmpty()) {
            try {
                jsonResp = new JSONObject(rawResponse);
            } catch (Exception e) {
                Log.w(TAG, "Response body is not valid JSON: " + rawResponse);
            }
        }

        if (responseCode >= 200 && responseCode < 300) {
            return new HttpResponse(responseCode, jsonResp, rawResponse);
        } else {
            String errorMsg = (jsonResp != null) ? jsonResp.optString("message", "HTTP Error " + responseCode) : "HTTP Error " + responseCode;
            throw new HttpException(responseCode, errorMsg);
        }
    }
}