package com.smartresto.cloud.config;

import com.smartresto.cloud.entity.IdempotencyEntity;
import com.smartresto.cloud.repository.IdempotencyRepository;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
public class IdempotencyFilter implements Filter {

    @Autowired
    private IdempotencyRepository idempotencyRepository;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String idempotencyKey = httpRequest.getHeader("X-Idempotency-Key");
        String tenantId = TenantInterceptor.getCurrentTenant();

        if (idempotencyKey != null && !idempotencyKey.trim().isEmpty() && tenantId != null) {
            Optional<IdempotencyEntity> existing = idempotencyRepository.findByIdempotencyKeyAndTenantId(idempotencyKey.trim(), tenantId);
            if (existing.isPresent()) {
                IdempotencyEntity cached = existing.get();
                httpResponse.setStatus(cached.getStatusCode());
                httpResponse.setContentType("application/json");
                httpResponse.getWriter().write(cached.getResponsePayload());
                return;
            }
        }

        chain.doFilter(request, response);
    }
}