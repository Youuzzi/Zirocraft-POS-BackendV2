package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.entity.*;
import com.zirocraft.billingsoftware.entity.enums.*;
import com.zirocraft.billingsoftware.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ShiftServiceImpl {

    private final ShiftRepository shiftRepository;
    private final ExpenseRepository expenseRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public Optional<ShiftEntity> getCurrentShift(String email) {
        return shiftRepository.findByUserEmailAndStatusAndDeletedAt(email, ShiftStatus.OPEN, 0L);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ShiftEntity openShift(String email, BigDecimal openingBalance) {
        UserEntity user = userRepository.findByEmailAndDeletedAt(email, 0L)
                .orElseThrow(() -> new RuntimeException("User tidak valid"));

        shiftRepository.findByUserEmailAndStatusAndDeletedAt(email, ShiftStatus.OPEN, 0L).ifPresent(s -> {
            s.setStatus(ShiftStatus.CLOSED);
            s.setEndTime(System.currentTimeMillis());
            shiftRepository.save(s);
        });

        ShiftEntity newShift = ShiftEntity.builder()
                .user(user)
                .openingBalance(openingBalance != null ? openingBalance : BigDecimal.ZERO)
                .totalSales(BigDecimal.ZERO)
                .totalSalesCash(BigDecimal.ZERO)
                .totalSalesNonCash(BigDecimal.ZERO)
                .totalExpenses(BigDecimal.ZERO)
                .expectedBalance(openingBalance != null ? openingBalance : BigDecimal.ZERO)
                .status(ShiftStatus.OPEN)
                .build();

        return shiftRepository.save(newShift);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExpenseEntity addExpense(Long shiftId, String desc, BigDecimal amount, String email) {
        ShiftEntity shift = shiftRepository.findByIdForUpdate(shiftId)
                .orElseThrow(() -> new RuntimeException("Shift not found!"));

        if (shift.getStatus() != ShiftStatus.OPEN) throw new RuntimeException("Shift closed!");

        UserEntity user = userRepository.findByEmailAndDeletedAt(email, 0L).orElseThrow();

        ExpenseEntity expense = ExpenseEntity.builder()
                .shift(shift)
                .user(user)
                .description(desc)
                .amount(amount)
                .build();
        expenseRepository.save(expense);

        shift.setTotalExpenses(shift.getTotalExpenses().add(amount));
        BigDecimal expected = shift.getOpeningBalance().add(shift.getTotalSalesCash()).subtract(shift.getTotalExpenses());
        shift.setExpectedBalance(expected);
        shiftRepository.save(shift);

        return expense;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ShiftEntity closeShift(Long shiftId, BigDecimal physicalCash) {
        ShiftEntity shift = shiftRepository.findByIdForUpdate(shiftId)
                .orElseThrow(() -> new RuntimeException("Shift not found!"));

        // FIX SINKRONISASI: Pakai OrderStatus.ACTIVE!
        if (orderRepository.existsByShift_IdAndOrderStatusAndDeletedAt(shiftId, OrderStatus.ACTIVE, 0L)) {
            throw new RuntimeException("Dilarang tutup shift! Masih ada nota ACTIVE.");
        }

        BigDecimal expected = shift.getOpeningBalance()
                .add(shift.getTotalSalesCash())
                .subtract(shift.getTotalExpenses());

        shift.setExpectedBalance(expected);
        shift.setActualBalance(physicalCash);
        shift.setVariance(physicalCash.subtract(expected));
        shift.setEndTime(System.currentTimeMillis());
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