
package com.zirocraft.billingsoftware.filter;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.repository.StoreRepository;
import com.zirocraft.billingsoftware.util.JwtUtil;
import jakarta.persistence.EntityManager;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * TenantFilter: HTTP-layer store scope enforcement.
 *
 * Responsibilities:
 * - Skip explicitly public endpoints and CORS preflight requests.
 * - Extract and validate store scope from the signed JWT.
 * - Reject missing, malformed, or invalid store scopes.
 * - Activate Hibernate tenant and soft-delete filters.
 * - Always clear StoreContext after request processing.
 *
 * Important:
 * Enabling a Hibernate filter here does not by itself prove that every
 * repository operation uses the same Hibernate Session. Integration tests
 * must verify the actual tenant-isolation behavior.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TenantFilter extends OncePerRequestFilter {

    private final EntityManager entityManager;
    private final JwtUtil jwtUtil;
    private final StoreRepository storeRepository;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // CORS preflight requests must not require a store-scoped JWT.
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // getServletPath() excludes the configured context path (/api/v1.0).
        String path = request.getServletPath();

        return isPathOrChild(path, "/uploads")
                || isPathOrChild(path, "/ws-ziro")
                || "/login".equals(path)
                || "/login/select-store".equals(path)
                || "/refresh".equals(path)
                || "/logout".equals(path)
                || "/util/encode".equals(path);
    }

    private boolean isPathOrChild(String path, String basePath) {
        return path.equals(basePath) || path.startsWith(basePath + "/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // Clear any stale context before processing this request.
        StoreContext.clear();

        try {
            Long storeId = extractStoreId(request);

            if (storeId == null) {
                log.warn(
                        "Request rejected because its JWT has no valid store scope: {}",
                        request.getServletPath()
                );

                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Valid authentication with a store scope is required."
                );
                return;
            }

            var storeOptional = storeRepository.findByIdAndDeletedAt(storeId, 0L);

            if (storeOptional.isEmpty()) {
                log.warn(
                        "Request rejected because store {} does not exist or is deleted.",
                        storeId
                );

                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "The requested store scope is invalid or unavailable."
                );
                return;
            }

            var store = storeOptional.get();

            log.debug(
                    "Request scope: storeId={}, tenantId={}",
                    storeId,
                    store.getTenantId()
            );

            StoreContext.setScope(storeId);

            // Keep these operations inside the try/finally boundary.
            // If session setup or request processing fails, StoreContext
            // must still be cleared.
            Session session = entityManager.unwrap(Session.class);

            session.enableFilter("tenantFilter")
                    .setParameter("tenantId", storeId);

            session.enableFilter("deletedFilter");

            filterChain.doFilter(request, response);

        } finally {
            StoreContext.clear();
        }
    }

    /**
     * Extracts a positive numeric storeId from the JWT.
     *
     * JwtUtil parses the signed JWT. A parsing failure, expired token,
     * missing claim, MAIN_STORE, or non-positive ID is rejected.
     */
    private Long extractStoreId(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {
            return null;
        }

        String token = authorization.substring(7).trim();

        if (token.isEmpty()) {
            return null;
        }

        try {
            String rawStoreId = jwtUtil.extractStoreId(token);

            if (rawStoreId == null
                    || rawStoreId.isBlank()
                    || "MAIN_STORE".equals(rawStoreId)) {
                return null;
            }

            long storeId = Long.parseLong(rawStoreId);

            return storeId > 0 ? storeId : null;

        } catch (RuntimeException exception) {
            // Do not log the token itself.
            log.warn(
                    "Unable to extract a valid store scope from the JWT: {}",
                    exception.getClass().getSimpleName()
            );
            return null;
        }
    }
}
