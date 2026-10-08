package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

   /*
    * Legacy/general queries.
    *
    * Jangan digunakan untuk operasi tenant-scoped.
    * Untuk operasi yang berasal dari store/user context,
    * gunakan method yang memiliki storeId.
    */
   Optional<UserEntity> findByEmailAndDeletedAt(
           String email,
           Long deletedAt
   );

   Optional<UserEntity> findByExternalIdAndDeletedAt(
           String externalId,
           Long deletedAt
   );

   Page<UserEntity> findByDeletedAt(
           Long deletedAt,
           Pageable pageable
   );

   /*
    * PHASE-1:
    * Explicit tenant boundary.
    */
   Optional<UserEntity> findByStoreIdAndEmailAndDeletedAt(
           Long storeId,
           String email,
           Long deletedAt
   );

   Optional<UserEntity> findByStoreIdAndExternalIdAndDeletedAt(
           Long storeId,
           String externalId,
           Long deletedAt
   );

   boolean existsByPinAndStoreIdAndDeletedAt(
           String pin,
           Long storeId,
           Long deletedAt
   );

   Page<UserEntity> findByStoreIdAndDeletedAt(
           Long storeId,
           Long deletedAt,
           Pageable pageable
   );

   @Query("""
        SELECT COUNT(u) > 0
        FROM UserEntity u
        WHERE u.pin = :pin
          AND u.storeId = :storeId
          AND u.deletedAt = 0
          AND u.role IN (
              'ROLE_SUPERVISOR',
              'ROLE_ADMIN',
              'ROLE_OWNER'
          )
    """)
   boolean verifySupervisor(
           @Param("pin") String pin,
           @Param("storeId") Long storeId
   );
}

