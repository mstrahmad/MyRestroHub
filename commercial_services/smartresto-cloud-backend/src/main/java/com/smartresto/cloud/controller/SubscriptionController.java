package com.smartresto.cloud.controller;

import com.smartresto.cloud.config.TenantInterceptor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/v1/subscription")
public class SubscriptionController {

    @GetMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifySubscription() {
        Map<String, Object> response = new HashMap<>();
        response.put("tenantId", TenantInterceptor.getCurrentTenant());
        response.put("status", "ACTIVE");
        response.put("planName", "Resto Pro Plan");
        response.put("expiryTimestampMs", System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000));
        response.put("offlineGracePeriodDays", 14);
        response.put("deviceLimit", 10);
        return ResponseEntity.ok(response);
    }
}