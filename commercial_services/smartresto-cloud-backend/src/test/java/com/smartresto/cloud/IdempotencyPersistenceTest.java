package com.smartresto.cloud;

import com.smartresto.cloud.entity.IdempotencyEntity;
import com.smartresto.cloud.repository.IdempotencyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class IdempotencyPersistenceTest {

    @Autowired
    private IdempotencyRepository idempotencyRepository;

    @BeforeEach
    public void setUp() {
        idempotencyRepository.deleteAll();
    }

    @Test
    public void testIdempotencyKeyPersistenceAndRetrieval() {
        String key = "idem_" + UUID.randomUUID().toString();
        String tenantId = "tenant_idem_101";

        IdempotencyEntity entity = new IdempotencyEntity(key, tenantId, "/v1/sync/delta", "{\"status\":\"SUCCESS\"}", 200);
        idempotencyRepository.save(entity);

        Optional<IdempotencyEntity> found = idempotencyRepository.findByIdempotencyKeyAndTenantId(key, tenantId);
        assertTrue(found.isPresent());
        assertEquals(200, found.get().getStatusCode());
        assertEquals("{\"status\":\"SUCCESS\"}", found.get().getResponsePayload());
    }

    @Test
    public void testIdempotencyKeyTenantScoping() {
        String key = "idem_shared_key_1001";
        String tenantAlpha = "tenant_alpha_idem";
        String tenantBeta = "tenant_beta_idem";

        idempotencyRepository.save(new IdempotencyEntity(key, tenantAlpha, "/v1/sync/delta", "{\"tenant\":\"alpha\"}", 200));

        Optional<IdempotencyEntity> alphaResult = idempotencyRepository.findByIdempotencyKeyAndTenantId(key, tenantAlpha);
        Optional<IdempotencyEntity> betaResult = idempotencyRepository.findByIdempotencyKeyAndTenantId(key, tenantBeta);

        assertTrue(alphaResult.isPresent());
        assertFalse(betaResult.isPresent());
    }
}