package com.smartresto.cloud;

import com.smartresto.cloud.entity.*;
import com.smartresto.cloud.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class MultiEntityPersistenceIntegrationTest {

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

    private String tenantId;

    @BeforeEach
    public void setUp() {
        cloudInvoiceRepository.deleteAll();
        cloudExpenseRepository.deleteAll();
        cloudPurchaseRepository.deleteAll();
        cloudRawMaterialRepository.deleteAll();
        cloudMenuItemRepository.deleteAll();

        tenantId = "tenant_multi_" + UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    public void testExpensePersistenceAndRetrieval() {
        CloudExpenseEntity exp = new CloudExpenseEntity("exp_101", tenantId, "2026-10-15", "Gas Cylinder", new BigDecimal("1500.00"), "CASH", "Refill cylinder");
        cloudExpenseRepository.save(exp);

        List<CloudExpenseEntity> list = cloudExpenseRepository.findByTenantId(tenantId);
        assertEquals(1, list.size());
        assertEquals("Gas Cylinder", list.get(0).getCategory());
        assertEquals(new BigDecimal("1500.00"), list.get(0).getAmount());
    }

    @Test
    public void testPurchasePersistenceAndRetrieval() {
        CloudPurchaseEntity pur = new CloudPurchaseEntity("pur_201", tenantId, "Suresh Dairy", "PUR-8812", "2026-10-15", new BigDecimal("3500.00"), new BigDecimal("3500.00"), BigDecimal.ZERO, "CASH");
        cloudPurchaseRepository.save(pur);

        List<CloudPurchaseEntity> list = cloudPurchaseRepository.findByTenantId(tenantId);
        assertEquals(1, list.size());
        assertEquals("Suresh Dairy", list.get(0).getSupplierName());
    }

    @Test
    public void testRawMaterialPersistenceAndRetrieval() {
        CloudRawMaterialEntity mat = new CloudRawMaterialEntity("mat_301", tenantId, "Paneer", "Dairy", new BigDecimal("15.0"), "kg", new BigDecimal("280.00"));
        cloudRawMaterialRepository.save(mat);

        List<CloudRawMaterialEntity> list = cloudRawMaterialRepository.findByTenantId(tenantId);
        assertEquals(1, list.size());
        assertEquals("Paneer", list.get(0).getName());
    }

    @Test
    public void testMenuItemPersistenceAndRetrieval() {
        CloudMenuItemEntity mi = new CloudMenuItemEntity("item_401", tenantId, "Butter Naan", "Main Course", new BigDecimal("40.00"), true);
        cloudMenuItemRepository.save(mi);

        List<CloudMenuItemEntity> list = cloudMenuItemRepository.findByTenantId(tenantId);
        assertEquals(1, list.size());
        assertEquals("Butter Naan", list.get(0).getName());
    }
}