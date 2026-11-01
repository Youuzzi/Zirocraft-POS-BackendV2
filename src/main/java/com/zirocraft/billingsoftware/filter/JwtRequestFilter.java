package com.zirocraft.billingsoftware.filter;

import com.zirocraft.billingsoftware.entity.AuthSessionEntity;
import com.zirocraft.billingsoftware.entity.MembershipEntity;
import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.entity.enums.MembershipStatus;
import com.zirocraft.billingsoftware.entity.enums.UserStatus;
import com.zirocraft.billingsoftware.repository.AuthSessionRepository;
import com.zirocraft.billingsoftware.repository.MembershipRepository;
import com.zirocraft.billingsoftware.repository.UserRepository;
import com.zirocraft.billingsoftware.util.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Memvalidasi access token pada setiap request.
 * Memeriksa: tipe token, sesi (sid) masih aktif, user dan membership masih aktif.
 * Role diambil dari database, bukan dari klaim JWT.
 */
@Component
@RequiredArgsConstructor
public class JwtRequestFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final AuthSessionRepository authSessionRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null
                && header.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            String token = header.substring(7).trim();

            try {
                Claims claims = jwtUtil.requireType(token, JwtUtil.TYPE_ACCESS);
                Authentication authentication = authenticate(claims, request);
                if (authentication != null) {
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (RuntimeException e) {
                // Token tidak valid, kedaluwarsa, atau tipenya salah.
                // Tidak ada autentikasi yang diset; endpoint bisnis akan menolak.
                logger.debug("JWT ditolak: " + e.getClass().getSimpleName());
            }
        }

        filterChain.doFilter(request, response);
    }

    private Authentication authenticate(Claims claims, HttpServletRequest request) {
        String email = claims.getSubject();
        Long storeId = Long.parseLong(claims.get(JwtUtil.STORE_ID_CLAIM, String.class));
        String sid = claims.get(JwtUtil.SESSION_ID_CLAIM, String.class);

        if (sid == null) {
            return null;
        }

        UserEntity user = userRepository.findByEmailAndDeletedAt(email, 0L)
                .filter(u -> u.getStatus() == UserStatus.ACTIVE)
                .orElse(null);
        if (user == null) {
            return null;
        }

        AuthSessionEntity session = authSessionRepository.findByExternalId(sid).orElse(null);
        long now = System.currentTimeMillis();

        if (session == null
                || session.isRevoked()
                || now >= session.getIdleExpiresAt()
                || now >= session.getAbsoluteExpiresAt()) {
            return null;
        }

        // Sesi harus milik user dan toko yang sama dengan token.
        if (!storeId.equals(session.getStoreId()) || !user.getId().equals(session.getUserId())) {
            return null;
        }

        MembershipEntity membership = membershipRepository
                .findByStoreIdAndUser_IdAndDeletedAt(storeId, user.getId(), 0L)
                .filter(m -> m.getStatus() == MembershipStatus.ACTIVE)
                .orElse(null);
        if (membership == null) {
            return null;
        }

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                user.getEmail(),
                null,
                List.of(new SimpleGrantedAuthority(membership.getRole().name()))
        );
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        return authentication;
    }
}