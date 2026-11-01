package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.entity.enums.UserStatus;
import com.zirocraft.billingsoftware.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * Autentikasi identitas global (email + password).
 * Tidak memuat role: role hanya berlaku di dalam toko yang dipilih (membership).
 */
@Service
@RequiredArgsConstructor
public class AppUserDetailService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        UserEntity user = userRepository
                .findByEmailAndDeletedAt(email.trim().toLowerCase(), 0L)
                .orElseThrow(() -> new UsernameNotFoundException("User tidak ditemukan."));

        long now = System.currentTimeMillis();
        boolean notLocked = user.getLockedUntil() == null || user.getLockedUntil() <= now;

        return new User(
                user.getEmail(),
                user.getPassword(),
                user.getStatus() == UserStatus.ACTIVE,
                true,
                true,
                notLocked,
                Collections.emptyList()
        );
    }
}