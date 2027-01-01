package com.smartresto.cloud.controller;

import com.smartresto.cloud.config.TenantInterceptor;
import com.smartresto.cloud.entity.CloudInvoiceEntity;
import com.smartresto.cloud.entity.IdempotencyEntity;
import com.smartresto.cloud.repository.CloudInvoiceRepository;
import com.smartresto.cloud.repository.IdempotencyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/v1/sync")
public class DeltaSyncController {

    @Autowired
    private CloudInvoiceRepository cloudInvoiceRepository;

    @Autowired
    private IdempotencyRepository idempotencyRepository;

    @PostMapping("/delta")
    public ResponseEntity<Map<String, Object>> processDeltaSync(
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody Map<String, Object> payload) {

        String tenantId = TenantInterceptor.getCurrentTenant();
        if (tenantId == null) {
            Map<String, Object> err = new HashMap<>();
            err.put("status", "ERROR");
            err.put("message", "Missing required tenant context");
            return ResponseEntity.badRequest().body(err);
        }

        String entityType = (String) payload.getOrDefault("entityType", "UNKNOWN");
        String entityId = (String) payload.getOrDefault("entityId", UUID.randomUUID().toString());

        if ("INVOICE".equalsIgnoreCase(entityType) || "POS_BILL".equalsIgnoreCase(entityType)) {
            CloudInvoiceEntity inv = new CloudInvoiceEntity(
                    entityId,
                    (String) payload.getOrDefault("restaurantId", "resto_1"),
                    tenantId,
                    (String) payload.getOrDefault("invoiceNo", "INV-" + System.currentTimeMillis()),
                    (String) payload.getOrDefault("customerName", "Walk-in"),
                    (String) payload.getOrDefault("customerPhone", ""),
                    new BigDecimal(payload.getOrDefault("subtotal", 100.0).toString()),
                    new BigDecimal(payload.getOrDefault("taxGst", 5.0).toString()),
                    new BigDecimal(payload.getOrDefault("grandTotal", 105.0).toString()),
                    (String) payload.getOrDefault("paymentMode", "CASH"),
                    (String) payload.getOrDefault("paymentStatus", "PAID")
            );
            cloudInvoiceRepository.save(inv);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("tenantId", tenantId);
        response.put("idempotencyKey", idempotencyKey != null ? idempotencyKey : "N/A");
        response.put("processedAtMs", System.currentTimeMillis());
        response.put("entityType", entityType);

        if (idempotencyKey != null && !idempotencyKey.trim().isEmpty()) {
            try {
                IdempotencyEntity iEntity = new IdempotencyEntity(
                        idempotencyKey.trim(),
                        tenantId,
                        "/v1/sync/delta",
                        "{\"status\":\"SUCCESS\",\"tenantId\":\"" + tenantId + "\",\"idempotencyKey\":\"" + idempotencyKey + "\"}",
                        200
                );
                idempotencyRepository.save(iEntity);
            } catch (Exception ignored) {}
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/delta")
    public ResponseEntity<Map<String, Object>> getDeltaUpdates(
            @RequestParam(value = "sinceTimestampMs", defaultValue = "0") long sinceTimestampMs) {

        String tenantId = TenantInterceptor.getCurrentTenant();
        if (tenantId == null) {
            Map<String, Object> err = new HashMap<>();
            err.put("status", "ERROR");
            err.put("message", "Missing required tenant context");
            return ResponseEntity.badRequest().body(err);
        }

        List<CloudInvoiceEntity> invoices = cloudInvoiceRepository.findByTenantId(tenantId);
        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("tenantId", tenantId);
        response.put("sinceTimestampMs", sinceTimestampMs);
        response.put("invoiceCount", invoices.size());
        response.put("invoices", invoices);

        return ResponseEntity.ok(response);
    }
}