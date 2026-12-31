package com.smartresto.cloud;

import com.smartresto.cloud.entity.CloudInvoiceEntity;
import com.smartresto.cloud.entity.TenantEntity;
import com.smartresto.cloud.repository.CloudInvoiceRepository;
import com.smartresto.cloud.repository.TenantRepository;
import com.smartresto.cloud.security.JwtTokenProvider;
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
public class PostgresRlsIntegrationTest {

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private CloudInvoiceRepository cloudInvoiceRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    private String tenantAlphaId;
    private String tenantBetaId;

    @BeforeEach
    public void setUp() {
        cloudInvoiceRepository.deleteAll();
        tenantRepository.deleteAll();

        tenantAlphaId = "tenant_alpha_" + UUID.randomUUID().toString().substring(0, 8);
        tenantBetaId = "tenant_beta_" + UUID.randomUUID().toString().substring(0, 8);

        tenantRepository.save(new TenantEntity(tenantAlphaId, "Alpha Bistro", "Owner Alpha", "alpha@resto.io", "9876543210"));
        tenantRepository.save(new TenantEntity(tenantBetaId, "Beta Diner", "Owner Beta", "beta@resto.io", "9988776655"));

        // Save Invoice for Tenant Alpha
        cloudInvoiceRepository.save(new CloudInvoiceEntity(
                "inv_alpha_1", "resto_alpha", tenantAlphaId, "INV-A101", "Walk-in Alpha", "9876543210",
                new BigDecimal("250.00"), new BigDecimal("12.50"), new BigDecimal("262.50"), "CASH", "PAID"
        ));

        // Save Invoice for Tenant Beta
        cloudInvoiceRepository.save(new CloudInvoiceEntity(
                "inv_beta_1", "resto_beta", tenantBetaId, "INV-B101", "Walk-in Beta", "9988776655",
                new BigDecimal("500.00"), new BigDecimal("25.00"), new BigDecimal("525.00"), "UPI", "PAID"
        ));
    }

    @Test
    public void testTenantAlphaCanReadOwnInvoices() {
        List<CloudInvoiceEntity> alphaInvoices = cloudInvoiceRepository.findByTenantId(tenantAlphaId);
        assertEquals(1, alphaInvoices.size());
        assertEquals("INV-A101", alphaInvoices.get(0).getInvoiceNo());
        assertEquals(tenantAlphaId, alphaInvoices.get(0).getTenantId());
    }

    @Test
    public void testTenantBetaCanReadOwnInvoices() {
        List<CloudInvoiceEntity> betaInvoices = cloudInvoiceRepository.findByTenantId(tenantBetaId);
        assertEquals(1, betaInvoices.size());
        assertEquals("INV-B101", betaInvoices.get(0).getInvoiceNo());
        assertEquals(tenantBetaId, betaInvoices.get(0).getTenantId());
    }

    @Test
    public void testCrossTenantIsolation() {
        List<CloudInvoiceEntity> alphaInvoices = cloudInvoiceRepository.findByTenantId(tenantAlphaId);
        List<CloudInvoiceEntity> betaInvoices = cloudInvoiceRepository.findByTenantId(tenantBetaId);

        for (CloudInvoiceEntity inv : alphaInvoices) {
            assertNotEquals(tenantBetaId, inv.getTenantId());
        }
        for (CloudInvoiceEntity inv : betaInvoices) {
            assertNotEquals(tenantAlphaId, inv.getTenantId());
        }
    }

    @Test
    public void testJwtTokenTenantClaims() {
        String tokenAlpha = jwtTokenProvider.generateToken("owner_alpha", tenantAlphaId, "RESTAURANT_OWNER");
        String tokenBeta = jwtTokenProvider.generateToken("owner_beta", tenantBetaId, "RESTAURANT_OWNER");

        assertEquals(tenantAlphaId, jwtTokenProvider.getTenantIdFromToken(tokenAlpha));
        assertEquals(tenantBetaId, jwtTokenProvider.getTenantIdFromToken(tokenBeta));
        assertNotEquals(jwtTokenProvider.getTenantIdFromToken(tokenAlpha), jwtTokenProvider.getTenantIdFromToken(tokenBeta));
    }
}