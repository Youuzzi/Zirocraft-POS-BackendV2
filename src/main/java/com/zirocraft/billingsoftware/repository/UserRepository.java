package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository identitas global.
 * Method yang mencari user "di dalam toko" lewat membership yang aktif.
 * Nama method dipertahankan agar pemanggil service tidak berubah.
 */
@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

   Optional<UserEntity> findByEmailAndDeletedAt(String email, Long deletedAt);

   Optional<UserEntity> findByExternalIdAndDeletedAt(String externalId, Long deletedAt);

   @Query("""
            SELECT m.user FROM MembershipEntity m
            WHERE m.storeId = :storeId
              AND m.user.email = :email
              AND m.user.deletedAt = :deletedAt
              AND m.deletedAt = :deletedAt
              AND m.status = com.zirocraft.billingsoftware.entity.enums.MembershipStatus.ACTIVE
              AND m.user.status = com.zirocraft.billingsoftware.entity.enums.UserStatus.ACTIVE
            """)
   Optional<UserEntity> findByStoreIdAndEmailAndDeletedAt(
           @Param("storeId") Long storeId,
           @Param("email") String email,
           @Param("deletedAt") Long deletedAt
   );

   @Query("""
            SELECT COUNT(m) FROM MembershipEntity m
            WHERE m.storeId = :storeId
              AND m.deletedAt = :deletedAt
              AND m.status = com.zirocraft.billingsoftware.entity.enums.MembershipStatus.ACTIVE
            """)
   long countByStoreIdAndDeletedAt(
           @Param("storeId") Long storeId,
           @Param("deletedAt") Long deletedAt
   );
}