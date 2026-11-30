package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.support.AbstractDatabaseIntegrationTest;
import com.zirocraft.billingsoftware.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class TenantIsolationIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL = "multi@zirocraft.test";

    @Autowired
    private JwtUtil jwtUtil;

    private Long storeA;
    private Long storeB;
    private Long userId;

    @BeforeEach
    void seedUserInTwoStoresOfTwoTenants() {
        storeA = insertStore(insertTenant(), "Toko A");
        storeB = insertStore(insertTenant(), "Toko B");
        userId = insertUser(EMAIL, PASSWORD, "ACTIVE");
        insertMembership(storeA, userId, "ROLE_OWNER", "ACTIVE");
        insertMembership(storeB, userId, "ROLE_KASIR", "ACTIVE");
    }

    @Test
    void accessTokenIsBoundToTheSelectedStoreOnly() throws Exception {
        Session sessionA = loginToStore(EMAIL, storeA);
        Session sessionB = loginToStore(EMAIL, storeB);

        Claims claimsA = jwtUtil.requireType(sessionA.access(), JwtUtil.TYPE_ACCESS);
        Claims claimsB = jwtUtil.requireType(sessionB.access(), JwtUtil.TYPE_ACCESS);

        assertThat(claimsA.get(JwtUtil.STORE_ID_CLAIM, String.class)).isEqualTo(storeA.toString());
        assertThat(claimsB.get(JwtUtil.STORE_ID_CLAIM, String.class)).isEqualTo(storeB.toString());
        assertThat(claimsA.get(JwtUtil.SESSION_ID_CLAIM, String.class))
                .isNotEqualTo(claimsB.get(JwtUtil.SESSION_ID_CLAIM, String.class));
    }

    @Test
    void sessionRowRecordsTheStoreItWasIssuedFor() throws Exception {
        loginToStore(EMAIL, storeB);

        Long sessionStore = jdbc.queryForObject(
                "SELECT store_id FROM tbl_auth_sessions WHERE user_id = ? ORDER BY id DESC LIMIT 1",
                Long.class, userId);

        assertThat(sessionStore).isEqualTo(storeB);
    }

    @Test
    void tokenForSoftDeletedStoreIsRejectedByTenantFilter() throws Exception {
        Session session = loginToStore(EMAIL, storeA);

        softDeleteStore(storeA);

        assertThat(status(getWithBearer("/items", session.access()))).isEqualTo(403);
    }

    @Test
    void websocketHandshakeRequiresStoreScopedAuthentication() throws Exception {
        String path = "/ws-ziro/info";
        int status = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(path)
                        .servletPath(path))
                .andReturn().getResponse().getStatus();

        assertThat(status).isEqualTo(401);
    }
}
