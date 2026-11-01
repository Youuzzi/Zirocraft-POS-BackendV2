package com.zirocraft.billingsoftware.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Penerbit dan validator JWT.
 * - selection : hanya untuk memilih toko.
 * - access    : akses endpoint bisnis, terikat ke toko dan sesi (klaim sid).
 * - refresh   : hanya untuk rotasi di /refresh. Hash-nya disimpan di database.
 */
@Component
public class JwtUtil {

    public static final String TYPE_CLAIM = "type";
    public static final String STORE_ID_CLAIM = "storeId";
    public static final String SESSION_ID_CLAIM = "sid";

    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_SELECTION = "selection";
    public static final String TYPE_REFRESH = "refresh";

    public static final long ACCESS_TTL_MS = 15L * 60 * 1000;
    public static final long SELECTION_TTL_MS = 5L * 60 * 1000;
    public static final long REFRESH_TTL_MS = 12L * 60 * 60 * 1000;

    @Value("${jwt.secret.key}")
    private String secretKey;

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public String extractStoreId(String token) {
        return extractAllClaims(token).get(STORE_ID_CLAIM, String.class);
    }

    public String generateSelectionToken(String email) {
        return build(email, claims(TYPE_SELECTION, null, null), SELECTION_TTL_MS);
    }

    public String generateAccessToken(String email, Long storeId, String sessionExternalId) {
        return build(email, claims(TYPE_ACCESS, storeId, sessionExternalId), ACCESS_TTL_MS);
    }

    public String generateRefreshToken(String email, Long storeId, String sessionExternalId) {
        return build(email, claims(TYPE_REFRESH, storeId, sessionExternalId), REFRESH_TTL_MS);
    }

    /**
     * Memvalidasi tanda tangan dan masa berlaku, lalu memastikan tipe token sesuai.
     */
    public Claims requireType(String token, String expectedType) {
        Claims claims = extractAllClaims(token);
        if (!expectedType.equals(claims.get(TYPE_CLAIM, String.class))) {
            throw new JwtException("Tipe token tidak sesuai");
        }
        return claims;
    }

    private Map<String, Object> claims(String type, Long storeId, String sessionId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(TYPE_CLAIM, type);
        if (storeId != null) {
            claims.put(STORE_ID_CLAIM, storeId.toString());
        }
        if (sessionId != null) {
            claims.put(SESSION_ID_CLAIM, sessionId);
        }
        return claims;
    }

    private String build(String subject, Map<String, Object> claims, long ttlMs) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setId(UUID.randomUUID().toString()) // jti: membuat setiap token unik
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + ttlMs))
                .signWith(SignatureAlgorithm.HS256, secretKey)
                .compact();
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .setSigningKey(secretKey)
                .parseClaimsJws(token)
                .getBody();
    }
}