package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Collections;

@Service
@RequiredArgsConstructor
public class AppUserDetailService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // SINKRONISASI: Gunakan deletedAt = 0L sesuai Standard v3.8
        UserEntity existingUser = userRepository.findByEmailAndDeletedAt(email, 0L)
                .orElseThrow(() -> new UsernameNotFoundException("User tidak ditemukan atau sudah dihapus."));

        return new User(
                existingUser.getEmail(),
                existingUser.getPassword(),
                Collections.singleton(new SimpleGrantedAuthority(existingUser.getRole()))
        );
    }
}