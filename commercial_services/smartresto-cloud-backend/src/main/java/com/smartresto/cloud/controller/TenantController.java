package com.smartresto.cloud.controller;

import com.smartresto.cloud.config.TenantInterceptor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/v1/tenant")
public class TenantController {

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerTenant(@RequestBody Map<String, String> body) {
        String restoName = body.getOrDefault("restaurantName", "Smart Resto Outlet");
        String ownerName = body.getOrDefault("ownerName", "Owner");
        String email = body.getOrDefault("email", "info@smartresto.io");

        Map<String, Object> response = new HashMap<>();
        response.put("status", "REGISTERED");
        response.put("tenantId", UUID.randomUUID().toString());
        response.put("restaurantName", restoName);
        response.put("ownerName", ownerName);
        response.put("email", email);
        response.put("subscriptionPlan", "PRO_PLAN");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getTenantProfile() {
        Map<String, Object> response = new HashMap<>();
        response.put("tenantId", TenantInterceptor.getCurrentTenant());
        response.put("restaurantName", "Smart Resto Main Branch");
        response.put("gstNo", "10AAAAA0000A1Z5");
        response.put("phone", "9876543210");
        return ResponseEntity.ok(response);
    }
}