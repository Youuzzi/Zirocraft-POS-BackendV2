package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.entity.*;
import com.zirocraft.billingsoftware.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShiftServiceImpl {

    private final ShiftRepository shiftRepository;
    private final ExpenseRepository expenseRepository;
    private final OrderRepository orderRepository;

    /**
     * Cari shift yang masih OPEN untuk user tertentu (Database-side Filter).
     */
    public Optional<ShiftEntity> getCurrentShift(String userId) {
        return shiftRepository.findByUserIdAndStatus(userId, "OPEN");
    }

    /**
     * Buka shift baru dan Force Close shift lama yang menggantung.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ShiftEntity openShift(String userId, BigDecimal openingBalance) {
        log.info("[ZIRO-LOG] Operator {} membuka shift baru.", userId);

        shiftRepository.findByUserIdAndStatus(userId, "OPEN").ifPresent(s -> {
            log.warn("[ZIRO-LOG] Menutup paksa shift menggantung ID: {}", s.getId());
            s.setStatus("CLOSED");
            s.setEndTime(new Timestamp(System.currentTimeMillis()));
            shiftRepository.save(s);
        });

        ShiftEntity newShift = ShiftEntity.builder()
                .userId(userId)
                .openingBalance(openingBalance != null ? openingBalance.setScale(4, RoundingMode.HALF_UP) : BigDecimal.ZERO)
                .totalSales(BigDecimal.ZERO)
                .totalExpenses(BigDecimal.ZERO)
                .status("OPEN").build();

        return shiftRepository.save(newShift);
    }

    /**
     * Mencatat Petty Cash. Langsung memotongExpected Balance secara logis.
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExpenseEntity addExpense(Long shiftId, String desc, BigDecimal amount, String userId) {
        ShiftEntity shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new RuntimeException("Shift tidak ditemukan!"));

        if (!"OPEN".equals(shift.getStatus())) {
            throw new RuntimeException("Gagal! Shift sudah berstatus CLOSED.");
        }

        ExpenseEntity expense = ExpenseEntity.builder()
                .shiftId(shiftId)
                .description(desc)
                .amount(amount.setScale(4, RoundingMode.HALF_UP))
                .userId(userId).build();

        expenseRepository.save(expense);

        // Update Akumulasi di Tabel Shift secara Atomic
        BigDecimal currentExp = shift.getTotalExpenses() != null ? shift.getTotalExpenses() : BigDecimal.ZERO;
        shift.setTotalExpenses(currentExp.add(amount).setScale(4, RoundingMode.HALF_UP));
        shiftRepository.save(shift);

        log.info("[ZIRO-LOG] Petty Cash Recorded: {} sebesar {}", desc, amount);
        return expense;
    }

    /**
     * Closing Shift (Reconciliation Guard).
     * Mencegah tutup shift jika ada nota pending dan menghitung Variance.
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public ShiftEntity closeShift(Long shiftId, BigDecimal physicalCash) {
        log.info("[ZIRO-LOG] Memulai rekonsiliasi penutupan Shift ID: {}", shiftId);

        // Pessimistic Lock via Repository (findByIdForUpdate) disarankan di sini
        ShiftEntity shift = shiftRepository.findById(shiftId)
                .orElseThrow(() -> new RuntimeException("Shift tidak ditemukan!"));

        if (!"OPEN".equals(shift.getStatus())) throw new RuntimeException("Shift sudah tutup!");

        // SHIFT GUARDIAN: Anti-Ghost Bill
        if (orderRepository.existsByShiftIdAndStatus(shiftId, "PENDING")) {
            throw new RuntimeException("Dilarang tutup shift! Selesaikan atau VOID semua nota PENDING.");
        }

        BigDecimal sales = shift.getTotalSales() != null ? shift.getTotalSales() : BigDecimal.ZERO;
        BigDecimal exp = shift.getTotalExpenses() != null ? shift.getTotalExpenses() : BigDecimal.ZERO;
        BigDecimal opening = shift.getOpeningBalance() != null ? shift.getOpeningBalance() : BigDecimal.ZERO;

        // Rumus ESB POS: Modal + Penjualan - Pengeluaran
        BigDecimal expected = opening.add(sales).subtract(exp).setScale(4, RoundingMode.HALF_UP);

        shift.setExpectedBalance(expected);
        shift.setActualBalance(physicalCash.setScale(4, RoundingMode.HALF_UP));
        shift.setVariance(physicalCash.subtract(expected).setScale(4, RoundingMode.HALF_UP));
        shift.setEndTime(new Timestamp(System.currentTimeMillis()));
        shift.setStatus("CLOSED");

        log.info("[ZIRO-LOG SUCCESS] Shift CLOSED. Selisih Kas: {}", shift.getVariance());
        return shiftRepository.save(shift);
    }

    public List<ShiftEntity> getClosedShifts() {
        return shiftRepository.findByStatusOrderByEndTimeDesc("CLOSED");
    }

    public List<ExpenseEntity> getAllExpenses() {
        return expenseRepository.findAll();
    }
}