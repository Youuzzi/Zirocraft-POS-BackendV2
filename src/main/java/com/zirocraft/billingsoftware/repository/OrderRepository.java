package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.OrderEntity;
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

    // Menghitung jumlah nota berdasarkan tanggal bisnis & store (v9.0 standard)
    @Query("SELECT COUNT(o) FROM OrderEntity o WHERE o.businessDate = :date AND o.storeId = :storeId")
    Integer countOrdersByDate(@Param("date") LocalDate date, @Param("storeId") Long storeId);

    // Pagination untuk laporan harian
    Page<OrderEntity> findByCreatedAtBetweenAndDeletedAt(Long start, Long end, Long deletedAt, Pageable pageable);

    // Menarik order yang sukses lunas untuk Dashboard
    @Query("SELECT o FROM OrderEntity o WHERE o.createdAt >= :start AND o.paymentStatus = 'PAID' AND o.deletedAt = 0")
    List<OrderEntity> findSuccessfulOrdersFrom(@Param("start") Long start);

    boolean existsByIdempotencyKeyAndStoreIdAndDeletedAt(String key, Long storeId, Long deletedAt);

    // SINKRONISASI V9.0: Menggunakan orderStatus (bukan status)
    List<OrderEntity> findByOrderStatusAndDeletedAtOrderByCreatedAtDesc(OrderStatus orderStatus, Long deletedAt);

    List<OrderEntity> findByOrderNumberContainingIgnoreCaseAndDeletedAt(String query, Long deletedAt);

    // Cek nota gantung sebelum tutup shift
    boolean existsByShift_IdAndOrderStatusAndDeletedAt(Long shiftId, OrderStatus orderStatus, Long deletedAt);
}