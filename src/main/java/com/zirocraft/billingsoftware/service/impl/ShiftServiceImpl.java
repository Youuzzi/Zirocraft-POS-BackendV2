package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.entity.ExpenseEntity;
import com.zirocraft.billingsoftware.entity.ShiftEntity;
import com.zirocraft.billingsoftware.entity.UserEntity;
import com.zirocraft.billingsoftware.entity.enums.OrderStatus;
import com.zirocraft.billingsoftware.entity.enums.ShiftStatus;
import com.zirocraft.billingsoftware.exception.BusinessException;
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

/**
 * Seluruh operasi shift dibatasi ke store aktif (StoreContext).
 * Tidak ada query shift atau user yang berjalan tanpa storeId.
 */
@Service
@RequiredArgsConstructor
public class ShiftServiceImpl {

    private final ShiftRepository shiftRepository;
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;
    private final OrderRepository orderRepository;

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ShiftEntity openShift(String email, BigDecimal openingBalance) {
        Long storeId = StoreContext.getStoreId();

        UserEntity user = userRepository.findByStoreIdAndEmailAndDeletedAt(storeId, email, 0L)
                .orElseThrow(() -> new BusinessException("User tidak valid untuk toko ini"));

        // Hanya menutup shift OPEN milik user ini di toko aktif.
        shiftRepository.findByUser_EmailAndStoreIdAndStatusAndDeletedAt(email, storeId, ShiftStatus.OPEN, 0L)
                .ifPresent(previous -> {
                    previous.setStatus(ShiftStatus.CLOSED);
                    previous.setEndTime(System.currentTimeMillis());
                    shiftRepository.save(previous);
                });

        BigDecimal opening = openingBalance != null ? openingBalance : BigDecimal.ZERO;

        ShiftEntity newShift = ShiftEntity.builder()
                .storeId(storeId)
                .user(user)
                .openedBy(user)
                .businessDate(LocalDate.now())
                .openingBalance(opening)
                .totalSales(BigDecimal.ZERO)
                .totalSalesCash(BigDecimal.ZERO)
                .totalSalesNonCash(BigDecimal.ZERO)
                .totalExpenses(BigDecimal.ZERO)
                .expectedBalance(opening)
                .status(ShiftStatus.OPEN)
                .startTime(System.currentTimeMillis())
                .build();

        return shiftRepository.save(newShift);
    }

    public Optional<ShiftEntity> getCurrentShift(String email) {
        Long storeId = StoreContext.getStoreId();
        return shiftRepository.findByUser_EmailAndStoreIdAndStatusAndDeletedAt(
                email, storeId, ShiftStatus.OPEN, 0L);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ExpenseEntity addExpense(Long shiftId, String desc, BigDecimal amount, String email) {
        Long storeId = StoreContext.getStoreId();

        ShiftEntity shift = shiftRepository.findByIdAndStoreIdForUpdate(shiftId, storeId)
                .orElseThrow(() -> new BusinessException("Shift tidak ditemukan di toko ini!"));

        if (shift.getStatus() != ShiftStatus.OPEN) {
            throw new BusinessException("Shift closed! Tidak bisa tambah pengeluaran.");
        }

        UserEntity user = userRepository.findByStoreIdAndEmailAndDeletedAt(storeId, email, 0L)
                .orElseThrow(() -> new BusinessException("User tidak valid untuk pengeluaran"));

        ExpenseEntity expense = ExpenseEntity.builder()
                .storeId(storeId)
                .shift(shift)
                .user(user)
                .description(desc)
                .amount(amount)
                .build();
        expenseRepository.save(expense);

        shift.setTotalExpenses(shift.getTotalExpenses().add(amount));
        BigDecimal expected = shift.getOpeningBalance()
                .add(shift.getTotalSalesCash())
                .subtract(shift.getTotalExpenses());
        shift.setExpectedBalance(expected);
        shiftRepository.save(shift);

        return expense;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ShiftEntity closeShift(Long shiftId, BigDecimal physicalCash, String email) {
        Long storeId = StoreContext.getStoreId();

        ShiftEntity shift = shiftRepository.findByIdAndStoreIdForUpdate(shiftId, storeId)
                .orElseThrow(() -> new BusinessException("Shift tidak ditemukan di toko ini!"));

        if (shift.getStatus() != ShiftStatus.OPEN) {
            throw new BusinessException("Shift sudah ditutup sebelumnya!");
        }

        if (orderRepository.existsByShift_IdAndOrderStatusAndDeletedAt(shiftId, OrderStatus.ACTIVE, 0L)) {
            throw new BusinessException("Dilarang tutup shift! Masih ada nota ACTIVE.");
        }

        UserEntity closedBy = userRepository.findByStoreIdAndEmailAndDeletedAt(storeId, email, 0L)
                .orElseThrow(() -> new BusinessException("User tidak valid untuk menutup shift"));

        BigDecimal expected = shift.getOpeningBalance()
                .add(shift.getTotalSalesCash())
                .subtract(shift.getTotalExpenses());

        shift.setExpectedBalance(expected);
        shift.setActualBalance(physicalCash);
        shift.setVariance(physicalCash.subtract(expected));
        shift.setEndTime(System.currentTimeMillis());
        shift.setClosedBy(closedBy);
        shift.setStatus(ShiftStatus.CLOSED);

        return shiftRepository.save(shift);
    }

    public List<ShiftEntity> getClosedShifts() {
        Long storeId = StoreContext.getStoreId();
        return shiftRepository.findByStoreIdAndStatusAndDeletedAtOrderByEndTimeDesc(
                storeId, ShiftStatus.CLOSED, 0L);
    }

    public List<ExpenseEntity> getAllExpenses() {
        Long storeId = StoreContext.getStoreId();
        return expenseRepository.findByStoreIdAndDeletedAt(storeId, 0L);
    }
}