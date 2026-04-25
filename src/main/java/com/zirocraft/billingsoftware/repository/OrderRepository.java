package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.OrderEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.sql.Timestamp;
import java.util.List;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    boolean existsByShiftIdAndStatus(Long shiftId, String status);

    List<OrderEntity> findByUserIdAndCreatedAtBetweenOrderByIdDesc(String userId, Timestamp start, Timestamp end, Pageable pageable);

    List<OrderEntity> findByCreatedAtBetweenOrderByIdDesc(Timestamp start, Timestamp end);

    boolean existsByIdempotencyKey(String idempotencyKey);

    // ==== LOGIC FIX: Menambah Filter Tanggal untuk Tab BILLS ====
    List<OrderEntity> findByStatusAndCreatedAtBetweenOrderByIdDesc(String status, Timestamp start, Timestamp end);

    List<OrderEntity> findByStatusOrderByIdDesc(String status);

    List<OrderEntity> findByOrderNumberContainingIgnoreCaseOrCustomerNameContainingIgnoreCaseOrderByIdDesc(String orderNum, String customerName);

    List<OrderEntity> findByCreatedAtBetweenAndStatus(Timestamp start, Timestamp end, String status);
}