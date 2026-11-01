package com.zirocraft.billingsoftware;

import com.zirocraft.billingsoftware.support.AbstractDatabaseIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class SessionExpiryIntegrationTest extends AbstractDatabaseIntegrationTest {

    private static final String EMAIL = "expiry@zirocraft.test";
    private static final long ELEVEN_HOURS_MS = 11L * 60 * 60 * 1000;

    private Long storeId;
    private Long userId;

    @BeforeEach
    void seedOneStoreWithKasir() {
        storeId = insertStore(insertTenant(), "Toko Expiry");
        userId = insertUser(EMAIL, PASSWORD, "ACTIVE");
        insertMembership(storeId, userId, "ROLE_KASIR", "ACTIVE");
    }

    @Test
    void idleExpiredSessionIsRejected() throws Exception {
        Session session = loginToStore(EMAIL, storeId);
        long past = System.currentTimeMillis() - 1000;

        jdbc.update("UPDATE tbl_auth_sessions SET idle_expires_at = ? WHERE user_id = ?", past, userId);

        assertThat(status(refresh(session.refresh()))).isEqualTo(401);
        assertThat(status(getWithBearer("/items", session.access()))).isIn(401, 403);
    }

    @Test
    void absoluteExpiredSessionIsRejected() throws Exception {
        Session session = loginToStore(EMAIL, storeId);
        long past = System.currentTimeMillis() - 1000;

        // idle harus <= absolute (CHECK di skema), jadi keduanya diset ke waktu lampau.
        jdbc.update("UPDATE tbl_auth_sessions SET idle_expires_at = ?, absolute_expires_at = ? WHERE user_id = ?",
                past, past, userId);

        assertThat(status(refresh(session.refresh()))).isEqualTo(401);
        assertThat(status(getWithBearer("/items", session.access()))).isIn(401, 403);
    }

    @Test
    void expiredRefreshTokenIsRejected() throws Exception {
        Session session = loginToStore(EMAIL, storeId);
        long past = System.currentTimeMillis() - 1000;

        jdbc.update("UPDATE tbl_auth_refresh_tokens SET expires_at = ? "
                + "WHERE session_id = (SELECT id FROM tbl_auth_sessions WHERE user_id = ?)", past, userId);

        assertThat(status(refresh(session.refresh()))).isEqualTo(401);
    }

    @Test
    void successfulRefreshExtendsIdleWindow() throws Exception {
        Session session = loginToStore(EMAIL, storeId);

        MvcResult refreshed = refresh(session.refresh());
        assertThat(status(refreshed)).isEqualTo(200);

        Long idleExpiresAt = jdbc.queryForObject(
                "SELECT idle_expires_at FROM tbl_auth_sessions WHERE user_id = ?", Long.class, userId);

        assertThat(idleExpiresAt).isGreaterThan(System.currentTimeMillis() + ELEVEN_HOURS_MS);
    }

    @Test
    void concurrentRefreshWithSameTokenAllowsOnlyOne() throws Exception {
        Session session = loginToStore(EMAIL, storeId);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        Callable<Integer> attempt = () -> {
            start.await();
            return status(refresh(session.refresh()));
        };

        try {
            Future<Integer> first = pool.submit(attempt);
            Future<Integer> second = pool.submit(attempt);
            start.countDown();

            List<Integer> statuses = List.of(
                    first.get(30, TimeUnit.SECONDS),
                    second.get(30, TimeUnit.SECONDS)
            );

            assertThat(statuses).containsExactlyInAnyOrder(200, 401);
        } finally {
            pool.shutdownNow();
        }
    }
}