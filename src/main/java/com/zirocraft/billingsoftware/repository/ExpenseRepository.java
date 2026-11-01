package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.ExpenseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<ExpenseEntity, Long> {

    List<ExpenseEntity> findByStoreIdAndDeletedAt(Long storeId, Long deletedAt);
}