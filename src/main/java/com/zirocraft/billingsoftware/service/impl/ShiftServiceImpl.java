package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.entity.ExpenseEntity;
import com.zirocraft.billingsoftware.entity.ShiftEntity;
import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.entity.enums.OrderStatus;
import com.zirocraft.billingsoftware.entity.enums.ShiftStatus;
import com.zirocraft.billingsoftware.repository.ExpenseRepository;
import com.zirocraft.billingsoftware.repository.OrderRepository;
import com.zirocraft.billingsoftware.repository.ShiftRepository;
import com.zirocraft.billingsoftware.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ShiftServiceImpl {

    private final ShiftRepository shiftRepository;
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;
    private final OrderRepository orderRepository;

    /**
     * PHASE 1: openShift sets openedBy to authenticated user
     * PHASE 2: Ensure business_date is set correctly
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ShiftEntity openShift(String email, BigDecimal openingBalance) {
        UserEntity user = userRepository.findByEmailAndDeletedAt(email, 0L)
                .orElseThrow(() -> new RuntimeException("User tidak valid"));

        // PHASE 2: Auto-close any open shifts for this user (only 1 active shift per user)
        shiftRepository.findByUserEmailAndStatusAndDeletedAt(email, ShiftStatus.OPEN, 0L).ifPresent(s -> {
            s.setStatus(ShiftStatus.CLOSED);
            s.setEndTime(System.currentTimeMillis());
            shiftRepository.save(s);
        });

        // PHASE 2: Use today's business date for shift
        LocalDate businessDate = LocalDate.now();

        ShiftEntity newShift = ShiftEntity.builder()
                .user(user)
                .openedBy(user)
                .businessDate(businessDate)
                .openingBalance(openingBalance != null ? openingBalance : BigDecimal.ZERO)
                .totalSales(BigDecimal.ZERO)
                .totalSalesCash(BigDecimal.ZERO)
                .totalSalesNonCash(BigDecimal.ZERO)
                .totalExpenses(BigDecimal.ZERO)
                .expectedBalance(openingBalance != null ? openingBalance : BigDecimal.ZERO)
                .status(ShiftStatus.OPEN)
                .startTime(System.currentTimeMillis())
                .build();

        return shiftRepository.save(newShift);
    }

    public Optional<ShiftEntity> getCurrentShift(String email) {
        return shiftRepository.findByUserEmailAndStatusAndDeletedAt(email, ShiftStatus.OPEN, 0L);
    }

    /**
     * PHASE 2: addExpense uses pessimistic lock on shift to prevent race conditions
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExpenseEntity addExpense(Long shiftId, String desc, BigDecimal amount, String email) {
        // PHASE 2: Use pessimistic lock to ensure shift is not being modified elsewhere
        ShiftEntity shift = shiftRepository.findByIdForUpdate(shiftId)
                .orElseThrow(() -> new RuntimeException("Shift not found!"));

        if (shift.getStatus() != ShiftStatus.OPEN) {
            throw new RuntimeException("Shift closed! Tidak bisa tambah pengeluaran.");
        }

        UserEntity user = userRepository.findByEmailAndDeletedAt(email, 0L)
                .orElseThrow(() -> new RuntimeException("User tidak valid untuk pengeluaran"));

        ExpenseEntity expense = ExpenseEntity.builder()
                .shift(shift)
                .user(user)
                .description(desc)
                .amount(amount)
                .build();
        expenseRepository.save(expense);

        // PHASE 2: Update shift totals with locked shift
        shift.setTotalExpenses(shift.getTotalExpenses().add(amount));
        BigDecimal expected = shift.getOpeningBalance()
                .add(shift.getTotalSalesCash())
                .subtract(shift.getTotalExpenses());
        shift.setExpectedBalance(expected);
        shiftRepository.save(shift);

        return expense;
    }

    /**
     * PHASE 2: closeShift validates shift state and sets closedBy
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ShiftEntity closeShift(Long shiftId, BigDecimal physicalCash, String email) {
        // PHASE 2: Use pessimistic lock to ensure atomicity
        ShiftEntity shift = shiftRepository.findByIdForUpdate(shiftId)
                .orElseThrow(() -> new RuntimeException("Shift not found!"));

        if (shift.getStatus() != ShiftStatus.OPEN) {
            throw new RuntimeException("Shift sudah ditutup sebelumnya!");
        }

        // PHASE 2: Verify no active orders before closing
        if (orderRepository.existsByShift_IdAndOrderStatusAndDeletedAt(shiftId, OrderStatus.ACTIVE, 0L)) {
            throw new RuntimeException("Dilarang tutup shift! Masih ada nota ACTIVE.");
        }

        UserEntity closedByUser = userRepository.findByEmailAndDeletedAt(email, 0L)
                .orElseThrow(() -> new RuntimeException("User tidak valid untuk menutup shift"));

        // PHASE 2: Calculate final balances
        BigDecimal expected = shift.getOpeningBalance()
                .add(shift.getTotalSalesCash())
                .subtract(shift.getTotalExpenses());

        shift.setExpectedBalance(expected);
        shift.setActualBalance(physicalCash);
        shift.setVariance(physicalCash.subtract(expected));
        shift.setEndTime(System.currentTimeMillis());
        shift.setClosedBy(closedByUser);
        shift.setStatus(ShiftStatus.CLOSED);

        return shiftRepository.save(shift);
    }

    public List<ShiftEntity> getClosedShifts() {
        return shiftRepository.findByStatusAndDeletedAtOrderByEndTimeDesc(ShiftStatus.CLOSED, 0L);
    }

    public List<ExpenseEntity> getAllExpenses() {
        return expenseRepository.findByDeletedAt(0L);
    }
}