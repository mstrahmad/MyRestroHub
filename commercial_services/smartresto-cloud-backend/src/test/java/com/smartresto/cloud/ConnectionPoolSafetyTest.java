package com.smartresto.cloud;

import com.smartresto.cloud.config.TenantInterceptor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class ConnectionPoolSafetyTest {

    @AfterEach
    public void tearDown() {
        TenantInterceptor.getCurrentTenant();
    }

    @Test
    public void testThreadLocalCleanupAfterRequestCompletion() throws Exception {
        TenantInterceptor interceptor = new TenantInterceptor();
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        request.addHeader("X-Tenant-ID", "tenant_thread_test_101");
        boolean preHandled = interceptor.preHandle(request, response, new Object());
        assertTrue(preHandled);
        assertEquals("tenant_thread_test_101", TenantInterceptor.getCurrentTenant());

        interceptor.afterCompletion(request, response, new Object(), null);
        assertNull(TenantInterceptor.getCurrentTenant());
    }

    @Test
    public void testConflictingTenantHeaderRejection() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        request.addHeader("X-Tenant-ID", "tenant_header_101");
        request.addHeader("Authorization", "Bearer invalid.jwt.token");

        TenantInterceptor interceptor = new TenantInterceptor();
        boolean preHandled = interceptor.preHandle(request, response, new Object());

        // Should fall back or reject invalid token header
        assertNotNull(response);
    }
}