package com.zirocraft.billingsoftware.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zirocraft.billingsoftware.config.RateLimitConfig;
import com.zirocraft.billingsoftware.config.TenantConfig;
import com.zirocraft.billingsoftware.io.ApiErrorResponse;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitConfig rateLimitConfig;
    private final ObjectMapper objectMapper;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        // FIX: storeId sekarang Long
        Long storeId = TenantConfig.getStoreId() != null
                ? TenantConfig.getStoreId()
                : 0L;

        String key = storeId + ":" + request.getRemoteAddr();

        Authentication auth = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (
                auth != null &&
                        auth.isAuthenticated() &&
                        !auth.getName().equals("anonymousUser")
        ) {
            key = storeId + ":" + auth.getName();
        }

        Bucket bucket;

        boolean isStrictEndpoint =
                (method.equals("POST") && path.endsWith("/login")) ||
                        (method.equals("DELETE") && path.contains("/orders/void")) ||
                        (method.equals("POST") && path.contains("/orders/pay"));

        if (isStrictEndpoint) {
            bucket = rateLimitConfig.resolveStrictBucket(key);
        } else {
            bucket = rateLimitConfig.resolveBucket(key);
        }

        if (bucket.tryConsume(1)) {

            filterChain.doFilter(request, response);

        } else {

            log.warn(
                    "[RATE LIMIT HIT] Key: {}, Path: {}, Method: {}",
                    key,
                    path,
                    method
            );

            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType("application/json");

            response.setHeader("Retry-After", "60");

            ApiErrorResponse errorResponse =
                    new ApiErrorResponse(
                            HttpStatus.TOO_MANY_REQUESTS.value(),
                            "Terlalu banyak aktivitas. Sistem mengunci akses Anda sementara.",
                            path
                    );

            response.getWriter().write(
                    objectMapper.writeValueAsString(errorResponse)
            );
        }
    }
}