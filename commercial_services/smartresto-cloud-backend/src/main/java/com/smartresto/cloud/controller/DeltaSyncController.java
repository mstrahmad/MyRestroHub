package com.smartresto.cloud.controller;

import com.smartresto.cloud.config.TenantInterceptor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/v1/sync")
public class DeltaSyncController {

    @PostMapping("/delta")
    public ResponseEntity<Map<String, Object>> processDeltaSync(
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody Map<String, Object> payload) {

        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("tenantId", TenantInterceptor.getCurrentTenant());
        response.put("idempotencyKey", idempotencyKey != null ? idempotencyKey : "N/A");
        response.put("processedAtMs", System.currentTimeMillis());
        response.put("entityType", payload.getOrDefault("entityType", "UNKNOWN"));

        return ResponseEntity.ok(response);
    }
}