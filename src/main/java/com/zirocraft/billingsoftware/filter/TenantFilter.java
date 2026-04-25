package com.zirocraft.billingsoftware.filter;

import com.zirocraft.billingsoftware.config.TenantConfig;
import jakarta.persistence.EntityManager;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class TenantFilter implements Filter {

    @Autowired
    private EntityManager entityManager;

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        String tenantId = req.getHeader("X-Store-ID");

        if (tenantId == null || tenantId.isEmpty()) {
            tenantId = "MAIN_STORE"; // Default fallback
        }

        // Set context untuk digunakan di Service
        TenantConfig.setStoreId(tenantId);

        // Aktifkan Hibernate Filter secara Global untuk request ini
        Session session = entityManager.unwrap(Session.class);
        session.enableFilter("tenantFilter").setParameter("tenantId", tenantId);

        try {
            chain.doFilter(request, response);
        } finally {
            TenantConfig.clear();
        }
    }
}