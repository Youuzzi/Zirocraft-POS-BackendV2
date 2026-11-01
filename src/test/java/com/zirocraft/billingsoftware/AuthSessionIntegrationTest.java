package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.support.AbstractDatabaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class AuthSessionIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL = "kasir@zirocraft.test";

    private Long storeId;
    private Long userId;

    @BeforeEach
    void seedOneStoreWithKasir() {
        Long tenant = insertTenant();
        storeId = insertStore(tenant, "Toko Satu");
        userId = insertUser(EMAIL, PASSWORD, "ACTIVE");
        insertMembership(storeId, userId, "ROLE_KASIR", "ACTIVE");
    }

    @Test
    void loginReturnsStoresAndSelectionToken() throws Exception {
        MvcResult result = postJson("/login", Map.of("email", EMAIL, "password", PASSWORD));

        assertThat(status(result)).isEqualTo(200);
        assertThat(json(result).get("selectionToken").asText()).isNotBlank();
        assertThat(json(result).get("stores")).hasSize(1);
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        MvcResult result = postJson("/login", Map.of("email", EMAIL, "password", "salah"));

        assertThat(status(result)).isEqualTo(401);
    }

    @Test
    void suspendedUserCannotLogin() throws Exception {
        jdbc.update("UPDATE tbl_users SET status = 'SUSPENDED' WHERE id = ?", userId);

        MvcResult result = postJson("/login", Map.of("email", EMAIL, "password", PASSWORD));

        assertThat(status(result)).isEqualTo(403);
    }

    @Test
    void selectStoreIssuesAccessTokenAcceptedByBusinessEndpoint() throws Exception {
        Session session = loginToStore(EMAIL, storeId);

        // Endpoint /items mungkin mengembalikan 200 atau 404 saat data kosong.
        // Yang diuji di sini: lapisan keamanan tidak menolak token yang sah.
        assertThat(status(getWithBearer("/items", session.access()))).isNotIn(401, 403);
    }

    @Test
    void selectingStoreWithoutMembershipIsForbidden() throws Exception {
        Long otherStore = insertStore(insertTenant(), "Toko Dua");

        MvcResult login = postJson("/login", Map.of("email", EMAIL, "password", PASSWORD));
        String selectionToken = json(login).get("selectionToken").asText();

        MvcResult select = postJson("/login/select-store",
                Map.of("selectionToken", selectionToken, "storeId", otherStore));

        assertThat(status(select)).isEqualTo(403);
    }

    @Test
    void selectionTokenCannotAccessBusinessEndpoints() throws Exception {
        MvcResult login = postJson("/login", Map.of("email", EMAIL, "password", PASSWORD));
        String selectionToken = json(login).get("selectionToken").asText();

        assertThat(status(getWithBearer("/items", selectionToken))).isIn(401, 403);
    }

    @Test
    void refreshRotatesTokensAndNewAccessTokenWorks() throws Exception {
        Session session = loginToStore(EMAIL, storeId);

        MvcResult refreshed = refresh(session.refresh());

        assertThat(status(refreshed)).isEqualTo(200);
        String newAccess = json(refreshed).get("token").asText();
        String newRefresh = json(refreshed).get("refreshToken").asText();
        assertThat(newRefresh).isNotEqualTo(session.refresh());
        assertThat(status(getWithBearer("/items", newAccess))).isNotIn(401, 403);
    }

    @Test
    void reusingRotatedRefreshTokenRevokesWholeSession() throws Exception {
        Session session = loginToStore(EMAIL, storeId);
        String oldRefresh = session.refresh();

        MvcResult first = refresh(oldRefresh);
        assertThat(status(first)).isEqualTo(200);
        String newRefresh = json(first).get("refreshToken").asText();

        // Token lama dipakai lagi: harus ditolak, dan seluruh sesi dicabut.
        assertThat(status(refresh(oldRefresh))).isEqualTo(401);

        // Token baru yang tadinya sah ikut tidak berlaku karena sesi sudah dicabut.
        assertThat(status(refresh(newRefresh))).isEqualTo(401);

        String reason = jdbc.queryForObject(
                "SELECT revoked_reason FROM tbl_auth_sessions WHERE user_id = ?", String.class, userId);
        assertThat(reason).isEqualTo("REUSE_DETECTED");
    }

    @Test
    void logoutRevokesSessionForRefreshAndAccess() throws Exception {
        Session session = loginToStore(EMAIL, storeId);

        assertThat(status(postJson("/logout", Map.of("refreshToken", session.refresh()))))
                .isEqualTo(200);

        assertThat(status(refresh(session.refresh()))).isEqualTo(401);
        assertThat(status(getWithBearer("/items", session.access()))).isIn(401, 403);
    }

    @Test
    void revokedMembershipBlocksAccessAndRefresh() throws Exception {
        Session session = loginToStore(EMAIL, storeId);

        setMembershipStatus(userId, storeId, "REVOKED");

        assertThat(status(getWithBearer("/items", session.access()))).isIn(401, 403);
        assertThat(status(refresh(session.refresh()))).isEqualTo(403);
    }
}