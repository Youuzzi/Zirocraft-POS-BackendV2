package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.OrderEntity;
import com.zirocraft.billingsoftware.entity.enums.FulfillmentStatus;
import com.zirocraft.billingsoftware.entity.enums.OrderStatus;
import com.zirocraft.billingsoftware.entity.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    // Hitung total order per tanggal & store untuk penomoran nota
    @Query("SELECT COUNT(o) FROM OrderEntity o WHERE o.businessDate = :date AND o.storeId = :storeId")
    Integer countOrdersByDate(@Param("date") LocalDate date, @Param("storeId") Long storeId);

    // Cek idempotency key (Anti-double click)
    boolean existsByIdempotencyKeyAndStoreIdAndDeletedAt(String key, Long storeId, Long deletedAt);

    // Cek order gantung sebelum tutup shift
    boolean existsByShift_IdAndOrderStatusAndDeletedAt(Long shiftId, OrderStatus orderStatus, Long deletedAt);

    // =========================================================================
    // LEGACY QUERIES (Dipertahankan agar tidak membentur fitur eksisting)
    // =========================================================================

    @Query("SELECT o FROM OrderEntity o WHERE o.createdAt >= :start AND o.paymentStatus = 'PAID' AND o.deletedAt = 0")
    List<OrderEntity> findSuccessfulOrdersFrom(@Param("start") Long start);

    Page<OrderEntity> findByCreatedAtBetweenAndDeletedAt(Long start, Long end, Long deletedAt, Pageable pageable);

    List<OrderEntity> findByOrderStatusAndDeletedAtOrderByCreatedAtDesc(OrderStatus orderStatus, Long deletedAt);

    List<OrderEntity> findByOrderNumberContainingIgnoreCaseAndDeletedAt(String query, Long deletedAt);

    List<OrderEntity> findByOrderStatusAndFulfillmentStatusAndDeletedAtOrderByCreatedAtDesc(
            OrderStatus orderStatus, FulfillmentStatus fulfillmentStatus, Long deletedAt);

    // =========================================================================
    // PHASE 1: TENANT-ISOLATED METHODS
    // =========================================================================

    @Query("""
        SELECT o
        FROM OrderEntity o
        WHERE o.createdAt >= :start
          AND o.storeId = :storeId
          AND o.paymentStatus = 'PAID'
          AND o.deletedAt = 0
        """)
    List<OrderEntity> findSuccessfulOrdersFrom(
            @Param("start") Long start,
            @Param("storeId") Long storeId
    );

    @Query("SELECT o.shift.id FROM OrderEntity o WHERE o.id = :id AND o.storeId = :storeId AND o.deletedAt = :deletedAt")
    Optional<Long> findShiftIdByIdAndStoreIdAndDeletedAt(
            @Param("id") Long id,
            @Param("storeId") Long storeId,
            @Param("deletedAt") Long deletedAt
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM OrderEntity o WHERE o.id = :id AND o.storeId = :storeId AND o.deletedAt = :deletedAt")
    Optional<OrderEntity> findByIdAndStoreIdAndDeletedAtForUpdate(
            @Param("id") Long id,
            @Param("storeId") Long storeId,
            @Param("deletedAt") Long deletedAt
    );

    Optional<OrderEntity> findByIdAndStoreIdAndDeletedAt(
            Long id,
            Long storeId,
            Long deletedAt
    );

    Page<OrderEntity> findByStoreIdAndCreatedAtBetweenAndDeletedAt(
            Long storeId,
            Long start,
            Long end,
            Long deletedAt,
            Pageable pageable
    );

    List<OrderEntity> findByStoreIdAndOrderStatusAndDeletedAtOrderByCreatedAtDesc(
            Long storeId,
            OrderStatus orderStatus,
            Long deletedAt
    );

    List<OrderEntity> findByStoreIdAndOrderStatusAndPaymentStatusInAndDeletedAtOrderByCreatedAtDesc(
            Long storeId,
            OrderStatus orderStatus,
            Collection<PaymentStatus> paymentStatuses,
            Long deletedAt
    );

    List<OrderEntity> findByStoreIdAndOrderNumberContainingIgnoreCaseAndDeletedAt(
            Long storeId,
            String query,
            Long deletedAt
    );

    List<OrderEntity> findByStoreIdAndOrderStatusAndFulfillmentStatusAndDeletedAtOrderByCreatedAtDesc(
            Long storeId,
            OrderStatus orderStatus,
            FulfillmentStatus fulfillmentStatus,
            Long deletedAt
    );
}