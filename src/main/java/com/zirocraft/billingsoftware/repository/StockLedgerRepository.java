package com.zirocraft.billingsoftware.repository;

import com.zirocraft.billingsoftware.entity.StockLedgerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockLedgerRepository extends JpaRepository<StockLedgerEntity, Long> {
}