package com.zirocraft.billingsoftware.filter;

import com.zirocraft.billingsoftware.entity.MembershipEntity;
import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.entity.enums.MembershipStatus;
import com.zirocraft.billingsoftware.entity.enums.UserStatus;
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
import java.util.Optional;

/**
 * Memvalidasi access token pada setiap request.
 * Role dan status diambil dari database (membership + user), BUKAN dari klaim JWT.
 * Dengan begitu, pencabutan membership berlaku segera, tanpa menunggu token kedaluwarsa.
 */
@Component
@RequiredArgsConstructor
public class JwtRequestFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;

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
                String email = claims.getSubject();
                Long storeId = Long.parseLong(claims.get(JwtUtil.STORE_ID_CLAIM, String.class));

                Authentication authentication = authenticateInStore(email, storeId, request);
                if (authentication != null) {
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            } catch (RuntimeException e) {
                // Token tidak valid, kedaluwarsa, atau tipenya salah:
                // tidak ada autentikasi yang diset, endpoint bisnis akan menolak.
                logger.debug("JWT ditolak: " + e.getClass().getSimpleName());
            }
        }

        filterChain.doFilter(request, response);
    }

    private Authentication authenticateInStore(String email, Long storeId, HttpServletRequest request) {
        Optional<UserEntity> userOptional = userRepository.findByEmailAndDeletedAt(email, 0L);

        if (userOptional.isEmpty() || userOptional.get().getStatus() != UserStatus.ACTIVE) {
            return null;
        }

        UserEntity user = userOptional.get();

        Optional<MembershipEntity> membershipOptional =
                membershipRepository.findByStoreIdAndUser_IdAndDeletedAt(storeId, user.getId(), 0L);

        if (membershipOptional.isEmpty()
                || membershipOptional.get().getStatus() != MembershipStatus.ACTIVE) {
            return null;
        }

        MembershipEntity membership = membershipOptional.get();

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                user.getEmail(),
                null,
                List.of(new SimpleGrantedAuthority(membership.getRole().name()))
        );
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        return authentication;
    }
}