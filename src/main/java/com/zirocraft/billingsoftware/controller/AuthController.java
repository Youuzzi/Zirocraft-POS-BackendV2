package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.io.*;
import com.zirocraft.billingsoftware.repository.UserRepository;
import com.zirocraft.billingsoftware.service.impl.AppUserDetailService;
import com.zirocraft.billingsoftware.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final AppUserDetailService appUserDetailService;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    /**
     * LOGIN ENDPOINT: Gerbang masuk utama User, Admin, dan Owner.
     * Menggunakan Spring Security AuthenticationManager untuk verifikasi password.
     *
     * PHASE 0 FIX:
     * - AUTH-001: Pass storeId ke JwtUtil.generateToken()
     * - AUTH-002: Generate refreshToken dan rebuild AuthResponse dengan UserInfo nested
     * - AUTH-003: Use findByEmailAndDeletedAt(email, 0L) untuk soft-delete compatibility
     */
    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        log.info("ZIRO-LOG: Mencoba Login User: {}", request.getEmail());

        try {
            // 1. Proses Verifikasi Kredensial via Spring Security
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
            log.info("ZIRO-LOG: Autentikasi Berhasil untuk: {}", request.getEmail());

        } catch (BadCredentialsException e) {
            log.error("ZIRO-LOG ERROR: Password Salah untuk email: {}", request.getEmail());
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email atau password salah");
        } catch (DisabledException e) {
            log.error("ZIRO-LOG ERROR: Akun sedang dinonaktifkan: {}", request.getEmail());
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Akun Anda tidak aktif. Hubungi Owner.");
        } catch (Exception e) {
            log.error("ZIRO-LOG ERROR: Sistem Auth Gagal Total: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Masalah pada Server");
        }

        // 2. Jika Otentikasi Lolos, Generate JWT Token
        final UserDetails userDetails = appUserDetailService.loadUserByUsername(request.getEmail());

        // 3. Ambil Detail User dari database untuk response Frontend
        // AUTH-003: Use findByEmailAndDeletedAt dengan 0L untuk active records only
        UserEntity user = userRepository.findByEmailAndDeletedAt(request.getEmail(), 0L)
                .orElseThrow(() -> new RuntimeException("Data user hilang saat proses login."));

        // AUTH-001: Pass storeId ke generateToken untuk multi-tenant JWT payload
        final String jwToken = jwtUtil.generateToken(userDetails, user.getStoreId());

        // AUTH-002: Generate refresh token untuk token refresh flow
        final String refreshToken = jwtUtil.generateRefreshToken(userDetails);

        // AUTH-002: Build proper AuthResponse dengan UserInfo nested structure
        return AuthResponse.builder()
                .token(jwToken)
                .refreshToken(refreshToken)
                .expiresIn(3600L)
                .user(AuthResponse.UserInfo.builder()
                        .userId(user.getExternalId())
                        .name(user.getName())
                        .email(user.getEmail())
                        .role(user.getRole())
                        .storeId(user.getStoreId().toString())
                        .build())
                .build();
    }
}