package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.io.*;
import com.zirocraft.billingsoftware.repository.UserRepository;
import com.zirocraft.billingsoftware.service.impl.AppUserDetailService;
import com.zirocraft.billingsoftware.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User login, registration, token management")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final AppUserDetailService appUserDetailService;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @Operation(summary = "User Login", description = "Autentikasi user dan menghasilkan JWT Access Token serta Refresh Token")
    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        log.info("ZIRO-LOG: Mencoba Login User: {}", request.getEmail());

        try {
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

        final UserDetails userDetails = appUserDetailService.loadUserByUsername(request.getEmail());

        UserEntity user = userRepository.findByEmailAndDeletedAt(request.getEmail(), 0L)
                .orElseThrow(() -> new RuntimeException("Data user hilang saat proses login."));

        final String jwToken = jwtUtil.generateToken(userDetails, user.getStoreId());
        final String refreshToken = jwtUtil.generateRefreshToken(userDetails);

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

    /**
     * PHASE 6: Refresh token endpoint for frontend token rotation
     */
    @Operation(summary = "Refresh Token", description = "Menerbitkan access token dan refresh token baru menggunakan refresh token yang valid")
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody Map<String, String> payload) {
        String refreshToken = payload.get("refreshToken");
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Refresh token tidak valid");
        }

        // PHASE 6: Validate refresh token and issue new access token
        UserDetails userDetails = jwtUtil.validateRefreshToken(refreshToken);
        UserEntity user = userRepository.findByEmailAndDeletedAt(userDetails.getUsername(), 0L)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User tidak ditemukan"));

        String newToken = jwtUtil.generateToken(userDetails, user.getStoreId());
        String newRefreshToken = jwtUtil.generateRefreshToken(userDetails);

        AuthResponse response = AuthResponse.builder()
                .token(newToken)
                .refreshToken(newRefreshToken)
                .expiresIn(3600L)
                .user(AuthResponse.UserInfo.builder()
                        .userId(user.getExternalId())
                        .name(user.getName())
                        .email(user.getEmail())
                        .role(user.getRole())
                        .storeId(user.getStoreId().toString())
                        .build())
                .build();

        return ResponseEntity.ok(response);
    }
}