package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.entity.AuthSessionEntity;
import com.zirocraft.billingsoftware.entity.MembershipEntity;
import com.zirocraft.billingsoftware.entity.RefreshTokenEntity;
import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.entity.enums.MembershipStatus;
import com.zirocraft.billingsoftware.entity.enums.SessionRevokeReason;
import com.zirocraft.billingsoftware.entity.enums.SessionScope;
import com.zirocraft.billingsoftware.entity.enums.StoreRole;
import com.zirocraft.billingsoftware.entity.enums.UserStatus;
import com.zirocraft.billingsoftware.repository.AuthSessionRepository;
import com.zirocraft.billingsoftware.repository.MembershipRepository;
import com.zirocraft.billingsoftware.repository.RefreshTokenRepository;
import com.zirocraft.billingsoftware.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

/**
 * Pengelolaan sesi toko: pembuatan, rotasi refresh token, deteksi reuse, dan logout.
 *
 * Catatan transaksi: method yang mencabut sesi lalu melempar ResponseStatusException
 * memakai noRollbackFor, supaya pencabutan tetap tersimpan.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthSessionService {

    public static final long IDLE_TIMEOUT_MS = 12L * 60 * 60 * 1000;
    public static final long ABSOLUTE_TIMEOUT_MS = 7L * 24 * 60 * 60 * 1000;

    private final AuthSessionRepository sessionRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final MembershipRepository membershipRepository;
    private final JwtUtil jwtUtil;

    public record IssuedTokens(String accessToken, String refreshToken) {
    }

    public record RotatedSession(IssuedTokens tokens, UserEntity user, StoreRole role, Long storeId) {
    }

    private record Issued(IssuedTokens tokens, RefreshTokenEntity row) {
    }

    /** Dipanggil saat select-store berhasil. Membuat sesi STORE baru beserta refresh token pertama. */
    @Transactional
    public IssuedTokens openStoreSession(UserEntity user, Long storeId, String deviceInfo, String ipAddress) {
        long now = System.currentTimeMillis();

        AuthSessionEntity session = sessionRepository.save(AuthSessionEntity.builder()
                .user(user)
                .scope(SessionScope.STORE)
                .storeId(storeId)
                .createdAt(now)
                .lastSeenAt(now)
                .idleExpiresAt(now + IDLE_TIMEOUT_MS)
                .absoluteExpiresAt(now + ABSOLUTE_TIMEOUT_MS)
                .deviceInfo(truncate(deviceInfo, 255))
                .ipAddress(truncate(ipAddress, 64))
                .build());

        return issue(session, user).tokens();
    }

    /**
     * Rotasi refresh token. Refresh token lama dipakai satu kali.
     * Jika token yang sudah dipakai muncul lagi, seluruh sesi dicabut.
     */
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public RotatedSession rotate(String rawRefreshToken) {
        long now = System.currentTimeMillis();

        RefreshTokenEntity current = refreshTokenRepository
                .findByTokenHashForUpdate(sha256(rawRefreshToken))
                .orElseThrow(this::invalidSession);

        AuthSessionEntity session = sessionRepository.findById(current.getSessionId())
                .orElseThrow(this::invalidSession);

        // 1. Token sudah pernah dipakai: kemungkinan dicuri. Cabut seluruh sesi.
        if (current.getUsedAt() != null) {
            revokeSession(session, SessionRevokeReason.REUSE_DETECTED, now);
            log.warn("[SECURITY] Refresh token reuse detected. Session revoked.");
            throw invalidSession();
        }

        // 2. Token atau sesi sudah dicabut (misalnya karena logout).
        if (current.getRevokedAt() != null || session.isRevoked()) {
            throw invalidSession();
        }

        // 3. Batas waktu habis.
        if (now >= current.getExpiresAt()
                || now >= session.getIdleExpiresAt()
                || now >= session.getAbsoluteExpiresAt()) {
            revokeSession(session, SessionRevokeReason.EXPIRED, now);
            throw invalidSession();
        }

        // 4. Status user dan membership dicek ulang dari database.
        UserEntity user = session.getUser();
        if (user.getStatus() != UserStatus.ACTIVE) {
            revokeSession(session, SessionRevokeReason.ADMIN_REVOKED, now);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Akun Anda tidak aktif.");
        }

        MembershipEntity membership = membershipRepository
                .findByStoreIdAndUser_IdAndDeletedAt(session.getStoreId(), user.getId(), 0L)
                .filter(m -> m.getStatus() == MembershipStatus.ACTIVE)
                .orElse(null);

        if (membership == null) {
            revokeSession(session, SessionRevokeReason.MEMBERSHIP_REVOKED, now);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Akses ke toko ini sudah dicabut.");
        }

        // 5. Rotasi: perpanjang idle sesi dulu, lalu terbitkan token baru.
        session.setLastSeenAt(now);
        session.setIdleExpiresAt(Math.min(now + IDLE_TIMEOUT_MS, session.getAbsoluteExpiresAt()));
        sessionRepository.save(session);

        Issued next = issue(session, user);

        current.setUsedAt(now);
        current.setReplacedById(next.row().getId());
        refreshTokenRepository.save(current);

        return new RotatedSession(next.tokens(), user, membership.getRole(), session.getStoreId());
    }

    /** Logout: mencabut sesi yang memiliki refresh token ini. Selalu dianggap berhasil. */
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public void logout(String rawRefreshToken) {
        long now = System.currentTimeMillis();

        refreshTokenRepository.findByTokenHash(sha256(rawRefreshToken))
                .flatMap(token -> sessionRepository.findById(token.getSessionId()))
                .filter(session -> !session.isRevoked())
                .ifPresent(session -> revokeSession(session, SessionRevokeReason.LOGOUT, now));
    }

    private Issued issue(AuthSessionEntity session, UserEntity user) {
        long now = System.currentTimeMillis();

        String refresh = jwtUtil.generateRefreshToken(
                user.getEmail(), session.getStoreId(), session.getExternalId());

        RefreshTokenEntity row = refreshTokenRepository.save(RefreshTokenEntity.builder()
                .sessionId(session.getId())
                .tokenHash(sha256(refresh))
                .issuedAt(now)
                .expiresAt(Math.min(session.getIdleExpiresAt(), session.getAbsoluteExpiresAt()))
                .build());

        String access = jwtUtil.generateAccessToken(
                user.getEmail(), session.getStoreId(), session.getExternalId());

        return new Issued(new IssuedTokens(access, refresh), row);
    }

    private void revokeSession(AuthSessionEntity session, SessionRevokeReason reason, long now) {
        session.setRevokedAt(now);
        session.setRevokedReason(reason);
        sessionRepository.save(session);

        List<RefreshTokenEntity> tokens = refreshTokenRepository.findBySessionId(session.getId());
        for (RefreshTokenEntity token : tokens) {
            if (token.getUsedAt() == null && token.getRevokedAt() == null) {
                token.setRevokedAt(now);
                refreshTokenRepository.save(token);
            }
        }
    }

    private ResponseStatusException invalidSession() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesi tidak valid. Silakan login ulang.");
    }

    static String sha256(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 tidak tersedia", e);
        }
    }

    private static String truncate(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() > max ? value.substring(0, max) : value;
    }
}