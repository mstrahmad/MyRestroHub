package com.smartresto.cloud.config;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class IdempotencyFilter implements Filter {

    private final Set<String> processedKeys = ConcurrentHashMap.newKeySet();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String idempotencyKey = httpRequest.getHeader("X-Idempotency-Key");
        if (idempotencyKey != null && !idempotencyKey.trim().isEmpty()) {
            if (processedKeys.contains(idempotencyKey)) {
                httpResponse.setStatus(HttpServletResponse.SC_OK);
                httpResponse.getWriter().write("{\"status\":\"DUPLICATE_IGNORED\",\"idempotencyKey\":\"" + idempotencyKey + "\"}");
                return;
            }
            processedKeys.add(idempotencyKey);
        }

        chain.doFilter(request, response);
    }
}