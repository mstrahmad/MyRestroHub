package com.smartresto.cloud.controller;

import com.smartresto.cloud.config.TenantInterceptor;
import com.smartresto.cloud.entity.TenantEntity;
import com.smartresto.cloud.entity.UserEntity;
import com.smartresto.cloud.repository.TenantRepository;
import com.smartresto.cloud.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/v1/tenant")
public class TenantController {

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerTenant(@RequestBody Map<String, String> body) {
        String restoName = body.getOrDefault("restaurantName", "Smart Resto Outlet");
        String ownerName = body.getOrDefault("ownerName", "Owner");
        String email = body.getOrDefault("email", "info@" + System.currentTimeMillis() + ".io");
        String phone = body.getOrDefault("phone", "9876543210");
        String username = body.getOrDefault("username", email);
        String password = body.getOrDefault("password", "Pass1234");

        String tenantId = UUID.randomUUID().toString();
        TenantEntity tenant = new TenantEntity(tenantId, restoName, ownerName, email, phone);
        tenantRepository.save(tenant);

        UserEntity user = new UserEntity(UUID.randomUUID().toString(), tenantId, username, passwordEncoder.encode(password), "RESTAURANT_OWNER");
        userRepository.save(user);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "REGISTERED");
        response.put("tenantId", tenantId);
        response.put("restaurantName", restoName);
        response.put("ownerName", ownerName);
        response.put("email", email);
        response.put("subscriptionPlan", "PRO_PLAN");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getTenantProfile() {
        String tenantId = TenantInterceptor.getCurrentTenant();
        if (tenantId == null) {
            Map<String, Object> err = new HashMap<>();
            err.put("status", "ERROR");
            err.put("message", "Missing required tenant context");
            return ResponseEntity.badRequest().body(err);
        }

        Optional<TenantEntity> tenantOpt = tenantRepository.findByTenantId(tenantId);
        if (tenantOpt.isEmpty()) {
            Map<String, Object> err = new HashMap<>();
            err.put("status", "ERROR");
            err.put("message", "Tenant not found: " + tenantId);
            return ResponseEntity.status(404).body(err);
        }

        TenantEntity t = tenantOpt.get();
        Map<String, Object> response = new HashMap<>();
        response.put("tenantId", t.getTenantId());
        response.put("restaurantName", t.getRestaurantName());
        response.put("ownerName", t.getOwnerName());
        response.put("email", t.getEmail());
        response.put("phone", t.getPhone());
        response.put("subscriptionPlan", t.getSubscriptionPlan());

        return ResponseEntity.ok(response);
    }
}