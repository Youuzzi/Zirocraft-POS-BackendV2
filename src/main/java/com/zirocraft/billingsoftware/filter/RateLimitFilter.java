package com.zirocraft.billingsoftware.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zirocraft.billingsoftware.config.RateLimitConfig;
import com.zirocraft.billingsoftware.io.ApiErrorResponse;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Pembatas laju per IP.
 * Dapat dimatikan HANYA untuk test lewat ziropos.ratelimit.enabled=false.
 * Jangan set false di produksi.
 */
@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private final RateLimitConfig rateLimitConfig;
    private final ObjectMapper objectMapper;

    @Value("${ziropos.ratelimit.enabled:true}")
    private boolean enabled;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !enabled;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getRequestURI();
        String method = request.getMethod();

        // RateLimitFilter berjalan sebelum TenantFilter.
        // Gunakan IP sebagai key agar tidak bergantung pada tenant context.
        String key = "IP:" + request.getRemoteAddr();

        Bucket bucket;

        boolean isStrictEndpoint =
                (method.equals("POST") && path.endsWith("/login"))
                        || (method.equals("DELETE")
                        && path.contains("/orders/void"))
                        || (method.equals("POST")
                        && path.contains("/orders/pay"));

        if (isStrictEndpoint) {
            bucket = rateLimitConfig.resolveStrictBucket(key);
        } else {
            bucket = rateLimitConfig.resolveBucket(key);
        }

        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
            return;
        }

        log.warn(
                "[RATE LIMIT HIT] Key: {}, Path: {}, Method: {}",
                key,
                path,
                method
        );

        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Retry-After", "60");

        ApiErrorResponse errorResponse = new ApiErrorResponse(
                HttpStatus.TOO_MANY_REQUESTS.value(),
                "Terlalu banyak aktivitas. Sistem mengunci akses Anda sementara.",
                path
        );

        response.getWriter().write(
                objectMapper.writeValueAsString(errorResponse)
        );
    }
}