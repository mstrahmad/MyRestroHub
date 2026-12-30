package com.smartresto.cloud.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/v1/auth")
public class AuthController {

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String phone = body.getOrDefault("phone", "9876543210");
        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("accessToken", "eyJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJ1c2VyXzEwMSIsInRlbmFudF9pZCI6InRlbmFudF9kZWZhdWx0X2RlbW8ifQ.signed_jwt");
        response.put("expiresIn", 900);
        response.put("tenantId", "tenant_default_demo");
        response.put("userRole", "RESTAURANT_OWNER");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/pair-device")
    public ResponseEntity<Map<String, Object>> pairDevice(@RequestBody Map<String, String> body) {
        String deviceName = body.getOrDefault("deviceName", "POS Terminal 1");
        Map<String, Object> response = new HashMap<>();
        response.put("status", "PAIRED");
        response.put("deviceId", UUID.randomUUID().toString());
        response.put("deviceName", deviceName);
        response.put("pairedAt", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
}