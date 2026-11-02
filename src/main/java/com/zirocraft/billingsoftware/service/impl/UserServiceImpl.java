package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.entity.MembershipEntity;
import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.entity.enums.MembershipStatus;
import com.zirocraft.billingsoftware.entity.enums.StoreRole;
import com.zirocraft.billingsoftware.entity.enums.UserStatus;
import com.zirocraft.billingsoftware.exception.BusinessException;
import com.zirocraft.billingsoftware.io.PaginatedResponse;
import com.zirocraft.billingsoftware.io.UserRequest;
import com.zirocraft.billingsoftware.io.UserResponse;
import com.zirocraft.billingsoftware.repository.MembershipRepository;
import com.zirocraft.billingsoftware.repository.UserRepository;
import com.zirocraft.billingsoftware.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Manajemen anggota toko.
 * Identitas (email, password) bersifat global dan dibuat sekali.
 * Keanggotaan toko dan role dibuat per toko lewat membership.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final ZoneId JAKARTA = ZoneId.of("Asia/Jakarta");
    private static final DateTimeFormatter DTF = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse createUser(UserRequest request) {
        Long storeId = StoreContext.getStoreId();
        StoreRole role = normalizeAssignableRole(request.getRole());
        String email = request.getEmail().trim().toLowerCase();

        UserEntity user = userRepository.findByEmailAndDeletedAt(email, 0L).orElse(null);

        if (user == null) {
            user = userRepository.save(UserEntity.builder()
                    .email(email)
                    .name(request.getName())
                    .phone(request.getPhone())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .status(UserStatus.ACTIVE)
                    .build());
        } else if (membershipRepository
                .findByStoreIdAndUser_IdAndDeletedAt(storeId, user.getId(), 0L)
                .isPresent()) {
            throw new BusinessException("User ini sudah terdaftar di toko ini.");
        }

        MembershipEntity membership = membershipRepository.save(MembershipEntity.builder()
                .storeId(storeId)
                .user(user)
                .role(role)
                .status(MembershipStatus.ACTIVE)
                .pinHash(passwordEncoder.encode(generatePin()))
                .build());

        return toResponse(user, membership);
    }

    @Override
    @Transactional(readOnly = true)
    public PaginatedResponse<UserResponse> readUsers(int page, int size) {
        Long storeId = StoreContext.getStoreId();

        Page<MembershipEntity> memberships = membershipRepository.findByStoreIdAndDeletedAt(
                storeId,
                0L,
                PageRequest.of(page, size)
        );

        return PaginatedResponse.from(
                memberships.map(m -> toResponse(m.getUser(), m))
        );
    }

    @Override
    @Transactional
    public void deleteUser(String userExternalId) {
        Long storeId = StoreContext.getStoreId();

        MembershipEntity membership = membershipRepository
                .findByStoreIdAndUser_ExternalIdAndDeletedAt(storeId, userExternalId, 0L)
                .orElseThrow(() -> new BusinessException("User tidak ditemukan"));

        if (membership.getRole() == StoreRole.ROLE_OWNER) {
            throw new BusinessException("Dilarang menghapus OWNER!");
        }

        // Soft delete membership saja. Identitas global tetap ada agar riwayat transaksi utuh.
        membership.setDeletedAt(System.currentTimeMillis());
        membership.setStatus(MembershipStatus.REVOKED);
        membershipRepository.save(membership);
    }

    @Override
    @Transactional(readOnly = true)
    public String getUserRole(String email) {
        Long storeId = StoreContext.getStoreId();

        return userRepository.findByEmailAndDeletedAt(email.trim().toLowerCase(), 0L)
                .flatMap(user -> membershipRepository
                        .findByStoreIdAndUser_IdAndDeletedAt(storeId, user.getId(), 0L))
                .map(m -> m.getRole().name())
                .orElse("NONE");
    }

    /** Menerima "KASIR" atau "ROLE_KASIR". OWNER tidak bisa dibuat lewat endpoint ini. */
    private StoreRole normalizeAssignableRole(String raw) {
        String normalized = raw == null ? "" : raw.trim().toUpperCase();
        if (!normalized.startsWith("ROLE_")) {
            normalized = "ROLE_" + normalized;
        }

        StoreRole role;
        try {
            role = StoreRole.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Role tidak valid.");
        }

        if (role == StoreRole.ROLE_OWNER) {
            throw new BusinessException("Role OWNER tidak dapat dibuat melalui endpoint ini.");
        }
        return role;
    }

    private String generatePin() {
        SecureRandom random = new SecureRandom();
        return String.format("%06d", random.nextInt(1_000_000));
    }

    private UserResponse toResponse(UserEntity user, MembershipEntity membership) {
        return UserResponse.builder()
                .userId(user.getExternalId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(membership.getRole().name())
                .status(user.getStatus().name())
                .createdAt(format(user.getCreatedAt()))
                .updatedAt(format(user.getUpdatedAt()))
                .lastLogin(format(user.getLastLogin()))
                .build();
    }

    private String format(Long epochMillis) {
        if (epochMillis == null) {
            return null;
        }
        return Instant.ofEpochMilli(epochMillis).atZone(JAKARTA).toLocalDateTime().format(DTF);
    }
}