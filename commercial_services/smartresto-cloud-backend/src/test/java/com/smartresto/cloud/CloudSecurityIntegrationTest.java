package com.smartresto.cloud;

import com.smartresto.cloud.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class CloudSecurityIntegrationTest {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Test
    public void testJwtGenerationAndValidation() {
        String token = jwtTokenProvider.generateToken("owner101", "tenant_alpha", "RESTAURANT_OWNER");
        assertNotNull(token);
        assertTrue(jwtTokenProvider.validateToken(token));
        assertEquals("owner101", jwtTokenProvider.getUsernameFromToken(token));
        assertEquals("tenant_alpha", jwtTokenProvider.getTenantIdFromToken(token));
    }

    @Test
    public void testInvalidTokenValidation() {
        String invalidToken = "eyJhbGciOiJSUzI1NiJ9.invalid.token";
        assertFalse(jwtTokenProvider.validateToken(invalidToken));
    }

    @Test
    public void testTenantClaimMatching() {
        String token = jwtTokenProvider.generateToken("owner102", "tenant_beta", "RESTAURANT_OWNER");
        String extractedTenant = jwtTokenProvider.getTenantIdFromToken(token);
        assertEquals("tenant_beta", extractedTenant);
        assertNotEquals("tenant_alpha", extractedTenant);
    }
}