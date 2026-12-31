package com.smartresto.cloud.controller;

import com.smartresto.cloud.config.TenantInterceptor;
import com.smartresto.cloud.entity.TenantEntity;
import com.smartresto.cloud.repository.TenantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/v1/subscription")
public class SubscriptionController {

    @Autowired
    private TenantRepository tenantRepository;

    @GetMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifySubscription() {
        String tenantId = TenantInterceptor.getCurrentTenant();
        if (tenantId == null) {
            Map<String, Object> err = new HashMap<>();
            err.put("status", "ERROR");
            err.put("message", "Missing required tenant context");
            return ResponseEntity.badRequest().body(err);
        }

        Optional<TenantEntity> tenantOpt = tenantRepository.findByTenantId(tenantId);
        String planName = tenantOpt.isPresent() ? tenantOpt.get().getSubscriptionPlan() : "Resto Pro Plan";

        Map<String, Object> response = new HashMap<>();
        response.put("tenantId", tenantId);
        response.put("status", "ACTIVE");
        response.put("planName", planName);
        response.put("expiryTimestampMs", System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000));
        response.put("offlineGracePeriodDays", 14);
        response.put("deviceLimit", 10);
        return ResponseEntity.ok(response);
    }
}