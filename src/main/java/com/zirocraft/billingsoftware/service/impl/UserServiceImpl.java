package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.entity.enums.UserStatus;
import com.zirocraft.billingsoftware.io.PaginatedResponse;
import com.zirocraft.billingsoftware.io.UserRequest;
import com.zirocraft.billingsoftware.io.UserResponse;
import com.zirocraft.billingsoftware.repository.UserRepository;
import com.zirocraft.billingsoftware.service.UserService;
import com.zirocraft.billingsoftware.config.TenantConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse createUser(UserRequest request) {
        Long storeId = TenantConfig.getStoreId();
        if (userRepository.findByEmailAndDeletedAt(request.getEmail(), 0L).isPresent()) {
            throw new RuntimeException("Email ini sudah digunakan oleh user aktif.");
        }
        String pin = generateUniquePin(storeId);
        UserEntity user = UserEntity.builder()
                .email(request.getEmail())
                .name(request.getName())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .pin(passwordEncoder.encode(pin))
                .role(request.getRole().startsWith("ROLE_") ? request.getRole() : "ROLE_" + request.getRole())
                .status(UserStatus.ACTIVE)
                .build();
        return convertToResponse(userRepository.save(user));
    }

    private String generateUniquePin(Long storeId) {
        SecureRandom rand = new SecureRandom();
        String pin;
        boolean exists;
        do {
            pin = String.format("%06d", rand.nextInt(1000000));
            exists = userRepository.existsByPinAndStoreIdAndDeletedAt(pin, storeId, 0L);
        } while (exists);
        return pin;
    }

    @Override
    public PaginatedResponse<UserResponse> readUsers(int page, int size) {
        Page<UserEntity> userPage = userRepository.findByDeletedAt(0L, PageRequest.of(page, size));
        return PaginatedResponse.from(userPage.map(this::convertToResponse));
    }

    @Override
    @Transactional
    public void deleteUser(String id) {
        UserEntity user = userRepository.findByExternalIdAndDeletedAt(id, 0L)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));
        if (user.getRole().equals("ROLE_OWNER")) throw new RuntimeException("Dilarang menghapus OWNER!");
        user.setDeletedAt(System.currentTimeMillis());
        userRepository.save(user);
    }

    private UserResponse convertToResponse(UserEntity user) {
        DateTimeFormatter dtf = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        ZoneId zone = ZoneId.of("Asia/Jakarta");

        String createdAtStr = user.getCreatedAt() != null ?
                Instant.ofEpochMilli(user.getCreatedAt()).atZone(zone).toLocalDateTime().format(dtf) : null;
        String updatedAtStr = user.getUpdatedAt() != null ?
                Instant.ofEpochMilli(user.getUpdatedAt()).atZone(zone).toLocalDateTime().format(dtf) : null;
        String lastLoginStr = user.getLastLogin() != null ?
                Instant.ofEpochMilli(user.getLastLogin()).atZone(zone).toLocalDateTime().format(dtf) : null;

        return UserResponse.builder()
                .userId(user.getExternalId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .status(user.getStatus().name())
                .createdAt(createdAtStr)
                .updatedAt(updatedAtStr)
                .lastLogin(lastLoginStr)
                .build();
    }

    @Override
    public String getUserRole(String email) {
        return userRepository.findByEmailAndDeletedAt(email, 0L).map(UserEntity::getRole).orElse("ROLE_USER");
    }
}   