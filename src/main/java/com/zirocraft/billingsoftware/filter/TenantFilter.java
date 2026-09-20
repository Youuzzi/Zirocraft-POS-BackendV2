package com.zirocraft.billingsoftware.filter;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.exception.MissingStoreContextException;
import com.zirocraft.billingsoftware.repository.StoreRepository;
import com.zirocraft.billingsoftware.util.JwtUtil;
import jakarta.persistence.EntityManager;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * TenantFilter: HTTP Layer Store Scope Enforcement.
 * - Membaca & mengekstrak storeId dari JWT.
 * - Memvalidasi keberadaan toko (fail-closed jika tidak valid/ditemukan).
 * - Menyiapkan StoreContext dan mengaktifkan Hibernate Filter level database.
 * - Membersihkan context di blok finally (ThreadLocal cleanup).
 * - Diabaikan untuk publik endpoint (/login, /util/encode, /uploads).
 */
@Slf4j
@Component
public class TenantFilter implements Filter {

    @Autowired private EntityManager entityManager;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private StoreRepository storeRepository;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        String path = req.getRequestURI();

        if (path.contains("/login") || path.contains("/util/encode") || path.contains("/uploads")) {
            chain.doFilter(request, response);
            return;
        }

        try {
            Long storeId = null;
            String authHeader = req.getHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                try {
                    String token = authHeader.substring(7);
                    String extractedStoreId = jwtUtil.extractStoreId(token);
                    if (extractedStoreId != null && !extractedStoreId.isEmpty() && !extractedStoreId.equals("MAIN_STORE")) {
                        storeId = Long.parseLong(extractedStoreId);
                    }
                } catch (Exception e) {
                    log.warn("[PHASE-1] Failed to extract storeId from JWT: {}", e.getMessage());
                }
            }

            if (storeId == null) {
                throw new MissingStoreContextException(
                        "Store context not found in authentication token. Request requires explicit store scope."
                );
            }

            var storeOptional = storeRepository.findByIdAndDeletedAt(storeId, 0L);
            if (storeOptional.isEmpty()) {
                throw new MissingStoreContextException(
                        "Store ID " + storeId + " not found or deleted. Invalid store scope."
                );
            }

            var store = storeOptional.get();
            log.debug("[PHASE-1] Request scope: Store {} (Tenant: {})", storeId, store.getTenantId());

            StoreContext.setScope(storeId);

            Session session = entityManager.unwrap(Session.class);
            session.enableFilter("tenantFilter").setParameter("tenantId", storeId);
            session.enableFilter("deletedFilter");

            try {
                chain.doFilter(request, response);
            } finally {
                StoreContext.clear();
            }

        } catch (MissingStoreContextException e) {
            throw e;
        }
    }
}