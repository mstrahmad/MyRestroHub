package com.smartresto.cloud.config;

import com.smartresto.cloud.security.JwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class TenantInterceptor implements HandlerInterceptor {

    public static final String TENANT_HEADER = "X-Tenant-ID";
    public static final String AUTH_HEADER = "Authorization";
    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String authHeader = request.getHeader(AUTH_HEADER);
        String headerTenantId = request.getHeader(TENANT_HEADER);

        String jwtTenantId = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (jwtTokenProvider.validateToken(token)) {
                jwtTenantId = jwtTokenProvider.getTenantIdFromToken(token);
            }
        }

        // If JWT token is present, enforce claim matching
        if (jwtTenantId != null) {
            if (headerTenantId != null && !headerTenantId.trim().isEmpty() && !headerTenantId.trim().equalsIgnoreCase(jwtTenantId)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"Conflicting X-Tenant-ID header and JWT tenant claim\"}");
                return false;
            }
            CURRENT_TENANT.set(jwtTenantId);
            return true;
        }

        // If header tenant ID is supplied without token (e.g. initial onboarding endpoints)
        if (headerTenantId != null && !headerTenantId.trim().isEmpty()) {
            CURRENT_TENANT.set(headerTenantId.trim());
            return true;
        }

        // NO DEFAULT FALLBACK ALLOWED! Reject missing tenant context for protected endpoints
        if (request.getRequestURI().startsWith("/v1/sync") || request.getRequestURI().startsWith("/v1/tenant/profile")) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"status\":\"ERROR\",\"message\":\"Missing required tenant context\"}");
            return false;
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        CURRENT_TENANT.remove();
    }

    public static String getCurrentTenant() {
        return CURRENT_TENANT.get();
    }
}