package com.zirocraft.billingsoftware.filter;

import com.zirocraft.billingsoftware.config.TenantConfig;
import com.zirocraft.billingsoftware.util.JwtUtil;
import jakarta.persistence.EntityManager;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class TenantFilter implements Filter {

    @Autowired private EntityManager entityManager;
    @Autowired private JwtUtil jwtUtil;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        String path = req.getRequestURI();

        // 1. BYPASS: Jangan filter path publik (PENTING!)
        if (path.contains("/login") || path.contains("/util/encode") || path.contains("/uploads")) {
            chain.doFilter(request, response);
            return;
        }

        String authHeader = req.getHeader("Authorization");
        Long storeId = 1L; // DEFAULT v9.0 (Long)

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                String token = authHeader.substring(7);
                String extracted = jwtUtil.extractStoreId(token);
                if (extracted != null && !extracted.isEmpty() && !extracted.equals("MAIN_STORE")) {
                    storeId = Long.parseLong(extracted);
                }
            } catch (Exception e) {
                // Jika token bermasalah, biarkan JwtRequestFilter yang menangani 401
            }
        }

        TenantConfig.setStoreId(storeId);

        // 2. SINKRONISASI HIBERNATE: Pastikan parameter adalah Long
        Session session = entityManager.unwrap(Session.class);
        session.enableFilter("tenantFilter").setParameter("tenantId", storeId);
        session.enableFilter("deletedFilter");

        try {
            chain.doFilter(request, response);
        } finally {
            TenantConfig.clear();
        }
    }
}