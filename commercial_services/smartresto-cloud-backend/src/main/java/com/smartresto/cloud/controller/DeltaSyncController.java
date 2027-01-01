package com.smartresto.cloud.controller;

import com.smartresto.cloud.config.TenantInterceptor;
import com.smartresto.cloud.entity.*;
import com.smartresto.cloud.repository.*;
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
    private CloudExpenseRepository cloudExpenseRepository;

    @Autowired
    private CloudPurchaseRepository cloudPurchaseRepository;

    @Autowired
    private CloudRawMaterialRepository cloudRawMaterialRepository;

    @Autowired
    private CloudMenuItemRepository cloudMenuItemRepository;

    @Autowired
    private IdempotencyRepository idempotencyRepository;

    @PostMapping("/delta")
    @SuppressWarnings("unchecked")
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
        Map<String, Object> data = (Map<String, Object>) payload.getOrDefault("payload", payload);

        if ("INVOICE".equalsIgnoreCase(entityType) || "POS_BILL".equalsIgnoreCase(entityType)) {
            CloudInvoiceEntity inv = new CloudInvoiceEntity(
                    entityId,
                    (String) data.getOrDefault("restaurantId", "resto_1"),
                    tenantId,
                    (String) data.getOrDefault("invoiceNo", "INV-" + System.currentTimeMillis()),
                    (String) data.getOrDefault("customerName", "Walk-in"),
                    (String) data.getOrDefault("customerPhone", ""),
                    new BigDecimal(data.getOrDefault("subtotal", 100.0).toString()),
                    new BigDecimal(data.getOrDefault("taxGst", 5.0).toString()),
                    new BigDecimal(data.getOrDefault("grandTotal", 105.0).toString()),
                    (String) data.getOrDefault("paymentMode", "CASH"),
                    (String) data.getOrDefault("paymentStatus", "PAID")
            );
            cloudInvoiceRepository.save(inv);
        } else if ("EXPENSE".equalsIgnoreCase(entityType)) {
            CloudExpenseEntity exp = new CloudExpenseEntity(
                    entityId,
                    tenantId,
                    (String) data.getOrDefault("dateStr", "2026-10-15"),
                    (String) data.getOrDefault("category", "General"),
                    new BigDecimal(data.getOrDefault("amount", 0.0).toString()),
                    (String) data.getOrDefault("paymentMode", "CASH"),
                    (String) data.getOrDefault("note", "")
            );
            cloudExpenseRepository.save(exp);
        } else if ("PURCHASE".equalsIgnoreCase(entityType)) {
            CloudPurchaseEntity pur = new CloudPurchaseEntity(
                    entityId,
                    tenantId,
                    (String) data.getOrDefault("supplierName", "Supplier"),
                    (String) data.getOrDefault("billNo", "PUR-101"),
                    (String) data.getOrDefault("dateStr", "2026-10-15"),
                    new BigDecimal(data.getOrDefault("grandTotal", 0.0).toString()),
                    new BigDecimal(data.getOrDefault("paidAmount", 0.0).toString()),
                    new BigDecimal(data.getOrDefault("dueAmount", 0.0).toString()),
                    (String) data.getOrDefault("paymentMode", "CASH")
            );
            cloudPurchaseRepository.save(pur);
        } else if ("RAW_MATERIAL".equalsIgnoreCase(entityType)) {
            CloudRawMaterialEntity mat = new CloudRawMaterialEntity(
                    entityId,
                    tenantId,
                    (String) data.getOrDefault("name", "Material"),
                    (String) data.getOrDefault("category", "General"),
                    new BigDecimal(data.getOrDefault("quantity", 0.0).toString()),
                    (String) data.getOrDefault("unit", "pcs"),
                    new BigDecimal(data.getOrDefault("costPerUnit", 0.0).toString())
            );
            cloudRawMaterialRepository.save(mat);
        } else if ("MENU_ITEM".equalsIgnoreCase(entityType)) {
            CloudMenuItemEntity mi = new CloudMenuItemEntity(
                    entityId,
                    tenantId,
                    (String) data.getOrDefault("name", "Item"),
                    (String) data.getOrDefault("category", "Main Course"),
                    new BigDecimal(data.getOrDefault("price", 0.0).toString()),
                    Boolean.TRUE.equals(data.getOrDefault("inStock", true))
            );
            cloudMenuItemRepository.save(mi);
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
        List<CloudExpenseEntity> expenses = cloudExpenseRepository.findByTenantId(tenantId);
        List<CloudPurchaseEntity> purchases = cloudPurchaseRepository.findByTenantId(tenantId);
        List<CloudRawMaterialEntity> materials = cloudRawMaterialRepository.findByTenantId(tenantId);
        List<CloudMenuItemEntity> menuItems = cloudMenuItemRepository.findByTenantId(tenantId);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("tenantId", tenantId);
        response.put("sinceTimestampMs", sinceTimestampMs);
        response.put("invoiceCount", invoices.size());
        response.put("invoices", invoices);
        response.put("expenses", expenses);
        response.put("purchases", purchases);
        response.put("rawMaterials", materials);
        response.put("menuItems", menuItems);

        return ResponseEntity.ok(response);
    }
}