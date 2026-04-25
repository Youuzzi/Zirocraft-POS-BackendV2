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
        final String jwToken = jwtUtil.generateToken(userDetails);

        // 3. Ambil Detail User dari database untuk response Frontend (Role & Name)
        UserEntity user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Data user hilang saat proses login."));

        // 4. Kirim Payload Response ke React (Vite)
        return AuthResponse.builder()
                .email(user.getEmail())
                .token(jwToken)
                .role(user.getRole())
                .name(user.getName())
                .build();
    }
}