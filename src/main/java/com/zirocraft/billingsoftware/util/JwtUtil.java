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
import java.util.function.Function;

/**
 * Penerbit dan validator JWT. Setiap token membawa klaim "type":
 * - access    : akses endpoint bisnis, terikat ke satu toko.
 * - selection : hanya untuk memilih toko, tidak boleh dipakai di endpoint bisnis.
 * - refresh   : hanya untuk menerbitkan access token baru.
 */
@Component
public class JwtUtil {

    public static final String TYPE_CLAIM = "type";
    public static final String STORE_ID_CLAIM = "storeId";

    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_SELECTION = "selection";
    public static final String TYPE_REFRESH = "refresh";

    public static final long ACCESS_TTL_MS = 15L * 60 * 1000;
    public static final long SELECTION_TTL_MS = 5L * 60 * 1000;
    public static final long REFRESH_TTL_MS = 7L * 24 * 60 * 60 * 1000;

    @Value("${jwt.secret.key}")
    private String secretKey;

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public String extractStoreId(String token) {
        return extractAllClaims(token).get(STORE_ID_CLAIM, String.class);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        return claimsResolver.apply(extractAllClaims(token));
    }

    public String generateSelectionToken(String email) {
        return build(email, TYPE_SELECTION, null, SELECTION_TTL_MS);
    }

    public String generateAccessToken(String email, Long storeId) {
        return build(email, TYPE_ACCESS, storeId, ACCESS_TTL_MS);
    }

    public String generateRefreshToken(String email, Long storeId) {
        return build(email, TYPE_REFRESH, storeId, REFRESH_TTL_MS);
    }

    /**
     * Memvalidasi tanda tangan dan masa berlaku, lalu memastikan tipe token sesuai.
     * Melempar JwtException bila tidak valid, kedaluwarsa, atau tipe tidak sesuai.
     */
    public Claims requireType(String token, String expectedType) {
        Claims claims = extractAllClaims(token);
        if (!expectedType.equals(claims.get(TYPE_CLAIM, String.class))) {
            throw new JwtException("Tipe token tidak sesuai");
        }
        return claims;
    }

    private String build(String subject, String type, Long storeId, long ttlMs) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(TYPE_CLAIM, type);
        if (storeId != null) {
            claims.put(STORE_ID_CLAIM, storeId.toString());
        }

        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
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