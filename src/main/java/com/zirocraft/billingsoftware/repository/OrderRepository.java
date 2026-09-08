package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.OrderEntity;
import com.zirocraft.billingsoftware.entity.enums.FulfillmentStatus;
import com.zirocraft.billingsoftware.entity.enums.OrderStatus;
import com.zirocraft.billingsoftware.entity.enums.PaymentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    /**
     * Hitung total order per tanggal & store untuk penomoran nota
     */
    @Query("SELECT COUNT(o) FROM OrderEntity o WHERE o.businessDate = :date AND o.storeId = :storeId")
    Integer countOrdersByDate(@Param("date") LocalDate date, @Param("storeId") Long storeId);

    /**
     * Tarik transaksi lunas untuk kebutuhan dashboard
     */
    @Query("SELECT o FROM OrderEntity o WHERE o.createdAt >= :start AND o.paymentStatus = 'PAID' AND o.deletedAt = 0")
    List<OrderEntity> findSuccessfulOrdersFrom(@Param("start") Long start);

    /**
     * Pagination transaksi harian
     */
    Page<OrderEntity> findByCreatedAtBetweenAndDeletedAt(Long start, Long end, Long deletedAt, Pageable pageable);

    /**
     * Cek idempotency key (Anti-double click)
     */
    boolean existsByIdempotencyKeyAndStoreIdAndDeletedAt(String key, Long storeId, Long deletedAt);

    /**
     * Cari order berdasar status order
     */
    List<OrderEntity> findByOrderStatusAndDeletedAtOrderByCreatedAtDesc(OrderStatus orderStatus, Long deletedAt);

    /**
     * Cari order berdasar nomor nota
     */
    List<OrderEntity> findByOrderNumberContainingIgnoreCaseAndDeletedAt(String query, Long deletedAt);

    /**
     * Cek order gantung sebelum tutup shift
     */
    boolean existsByShift_IdAndOrderStatusAndDeletedAt(Long shiftId, OrderStatus orderStatus, Long deletedAt);

    /**
     * Phase 3: Query order berdasar fulfillment status (KDS / Dashboard)
     */
    List<OrderEntity> findByOrderStatusAndFulfillmentStatusAndDeletedAtOrderByCreatedAtDesc(
            OrderStatus orderStatus, FulfillmentStatus fulfillmentStatus, Long deletedAt);
}