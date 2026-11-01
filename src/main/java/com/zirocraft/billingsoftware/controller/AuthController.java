package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.entity.MembershipEntity;
import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.entity.enums.MembershipStatus;
import com.zirocraft.billingsoftware.entity.enums.UserStatus;
import com.zirocraft.billingsoftware.io.AuthRequest;
import com.zirocraft.billingsoftware.io.AuthResponse;
import com.zirocraft.billingsoftware.io.LoginStoresResponse;
import com.zirocraft.billingsoftware.io.SelectStoreRequest;
import com.zirocraft.billingsoftware.repository.MembershipRepository;
import com.zirocraft.billingsoftware.repository.StoreRepository;
import com.zirocraft.billingsoftware.repository.UserRepository;
import com.zirocraft.billingsoftware.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Login dua langkah, pemilihan toko, dan refresh token")
public class AuthController {

    private static final int MAX_FAILED_LOGIN = 5;
    private static final long LOCK_DURATION_MS = 15L * 60 * 1000;
    private static final long SELECTION_TTL_SECONDS = JwtUtil.SELECTION_TTL_MS / 1000;
    private static final long ACCESS_TTL_SECONDS = JwtUtil.ACCESS_TTL_MS / 1000;

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final StoreRepository storeRepository;
    private final JwtUtil jwtUtil;

    /**
     * Langkah 1: verifikasi identitas global, lalu kembalikan daftar toko yang bisa diakses.
     * Tidak mengeluarkan access token.
     */
    @Operation(summary = "Login langkah 1", description = "Verifikasi email dan password, mengembalikan daftar toko dan selectionToken")
    @PostMapping("/login")
    public LoginStoresResponse login(@RequestBody AuthRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        UserEntity user = userRepository.findByEmailAndDeletedAt(email, 0L).orElse(null);

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.getPassword())
            );
        } catch (BadCredentialsException e) {
            registerFailedLogin(user);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email atau password salah");
        } catch (DisabledException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Akun Anda tidak aktif. Hubungi pemilik toko.");
        } catch (LockedException e) {
            throw new ResponseStatusException(HttpStatus.LOCKED, "Akun terkunci sementara. Coba lagi beberapa menit lagi.");
        }

        user.setFailedLoginCount(0);
        user.setLockedUntil(null);
        user.setLastLogin(System.currentTimeMillis());
        userRepository.save(user);

        List<LoginStoresResponse.StoreOption> stores = membershipRepository
                .findByUser_IdAndDeletedAt(user.getId(), 0L)
                .stream()
                .filter(m -> m.getStatus() == MembershipStatus.ACTIVE)
                .map(m -> storeRepository.findByIdAndDeletedAt(m.getStoreId(), 0L)
                        .map(store -> LoginStoresResponse.StoreOption.builder()
                                .storeId(store.getId())
                                .storeName(store.getName())
                                .role(m.getRole().name())
                                .build())
                        .orElse(null))
                .filter(Objects::nonNull)
                .toList();

        if (stores.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Akun Anda tidak memiliki akses ke toko manapun.");
        }

        return LoginStoresResponse.builder()
                .selectionToken(jwtUtil.generateSelectionToken(email))
                .expiresIn(SELECTION_TTL_SECONDS)
                .stores(stores)
                .build();
    }

    /**
     * Langkah 2: validasi selection token dan hak akses ke toko yang dipilih,
     * lalu terbitkan access token dan refresh token yang terikat ke toko tersebut.
     */
    @Operation(summary = "Login langkah 2", description = "Memilih toko dan menerbitkan access token serta refresh token")
    @PostMapping("/login/select-store")
    public AuthResponse selectStore(@RequestBody SelectStoreRequest request) {
        Claims claims;
        try {
            claims = jwtUtil.requireType(request.getSelectionToken(), JwtUtil.TYPE_SELECTION);
        } catch (JwtException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesi pemilihan toko tidak valid atau kedaluwarsa.");
        }

        if (request.getStoreId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Toko wajib dipilih.");
        }

        UserEntity user = userRepository.findByEmailAndDeletedAt(claims.getSubject(), 0L)
                .filter(u -> u.getStatus() == UserStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesi pemilihan toko tidak valid."));

        return issueForStore(user, request.getStoreId());
    }

    /**
     * Menerbitkan access token baru dari refresh token yang valid.
     * Catatan: rotasi berbasis database dan deteksi reuse dikerjakan di tahap D1d.
     */
    @Operation(summary = "Refresh token", description = "Menerbitkan access token dan refresh token baru")
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshToken(@RequestBody Map<String, String> payload) {
        String refreshToken = payload.get("refreshToken");
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Refresh token tidak valid");
        }

        Claims claims;
        try {
            claims = jwtUtil.requireType(refreshToken, JwtUtil.TYPE_REFRESH);
        } catch (JwtException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token tidak valid atau kedaluwarsa.");
        }

        UserEntity user = userRepository.findByEmailAndDeletedAt(claims.getSubject(), 0L)
                .filter(u -> u.getStatus() == UserStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesi tidak lagi valid."));

        Long storeId = Long.parseLong(claims.get(JwtUtil.STORE_ID_CLAIM, String.class));

        return ResponseEntity.ok(issueForStore(user, storeId));
    }

    private AuthResponse issueForStore(UserEntity user, Long storeId) {
        MembershipEntity membership = membershipRepository
                .findByStoreIdAndUser_IdAndDeletedAt(storeId, user.getId(), 0L)
                .filter(m -> m.getStatus() == MembershipStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Anda tidak memiliki akses ke toko ini."));

        storeRepository.findByIdAndDeletedAt(storeId, 0L)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Toko tidak tersedia."));

        return AuthResponse.builder()
                .token(jwtUtil.generateAccessToken(user.getEmail(), storeId))
                .refreshToken(jwtUtil.generateRefreshToken(user.getEmail(), storeId))
                .expiresIn(ACCESS_TTL_SECONDS)
                .user(AuthResponse.UserInfo.builder()
                        .userId(user.getExternalId())
                        .name(user.getName())
                        .email(user.getEmail())
                        .role(membership.getRole().name())
                        .storeId(storeId.toString())
                        .build())
                .build();
    }

    /**
     * Mencatat kegagalan login. Dipanggil tanpa @Transactional agar tidak ikut di-rollback
     * ketika controller melempar ResponseStatusException.
     */
    private void registerFailedLogin(UserEntity user) {
        if (user == null) {
            return;
        }

        int failed = (user.getFailedLoginCount() == null ? 0 : user.getFailedLoginCount()) + 1;

        if (failed >= MAX_FAILED_LOGIN) {
            user.setLockedUntil(System.currentTimeMillis() + LOCK_DURATION_MS);
            user.setFailedLoginCount(0);
            log.warn("[SECURITY] Akun dikunci sementara setelah {} kali gagal login.", MAX_FAILED_LOGIN);
        } else {
            user.setFailedLoginCount(failed);
        }

        userRepository.save(user);
    }
}