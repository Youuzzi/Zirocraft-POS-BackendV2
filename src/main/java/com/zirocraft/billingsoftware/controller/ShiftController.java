package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.entity.ExpenseEntity;
import com.zirocraft.billingsoftware.entity.ShiftEntity;
import com.zirocraft.billingsoftware.service.impl.ShiftServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/shifts")
@RequiredArgsConstructor
@Tag(name = "Shifts", description = "Shift lifecycle - open, expense, close operations")
public class ShiftController {

    private final ShiftServiceImpl shiftService;

    @Operation(summary = "Get Current Active Shift", description = "Mendapatkan shift aktif milik user terautentikasi")
    @GetMapping("/current/{userId}")
    public ShiftEntity getCurrent(@PathVariable String userId, Principal principal) {
        if (!userId.equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Dilarang mengakses data sesi user lain!");
        }
        return shiftService.getCurrentShift(userId).orElse(null);
    }

    @Operation(summary = "Open Shift", description = "Membuka kasir/shift baru dengan saldo awal (opening balance)")
    @PostMapping("/open")
    public ShiftEntity open(@RequestBody Map<String, Object> payload,
                            Authentication auth) {
        String email = auth.getName();
        BigDecimal amount = new BigDecimal(payload.get("openingBalance").toString());
        return shiftService.openShift(email, amount);
    }

    @Operation(summary = "Add Expense", description = "Mencatat pengeluaran kas operasional saat shift berjalan")
    @PostMapping("/expense")
    public ExpenseEntity addExpense(@RequestBody Map<String, Object> payload,
                                    Authentication auth) {
        Long shiftId = Long.valueOf(payload.get("shiftId").toString());
        String desc = payload.get("description").toString();
        BigDecimal amount = new BigDecimal(payload.get("amount").toString());
        String email = auth.getName();

        return shiftService.addExpense(shiftId, desc, amount, email);
    }

    @Operation(summary = "Close Shift", description = "Menutup shift kasir beserta perhitungan fisik kas laci (actual balance)")
    @PostMapping("/close")
    public ShiftEntity close(@RequestBody Map<String, Object> payload,
                             Authentication auth) {
        Long shiftId = Long.valueOf(payload.get("shiftId").toString());
        BigDecimal actualCash = new BigDecimal(payload.get("actualBalance").toString());
        String email = auth.getName();
        return shiftService.closeShift(shiftId, actualCash, email);
    }

    @Operation(summary = "Get Shift History", description = "Riwayat seluruh shift yang telah ditutup (Admin/Owner)")
    @GetMapping("/history")
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_ADMIN')")
    public List<ShiftEntity> getShiftHistory() {
        return shiftService.getClosedShifts();
    }

    @Operation(summary = "Get All Shift Expenses", description = "Melihat log pengeluaran operasional toko")
    @GetMapping("/expenses/all")
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_ADMIN', 'ROLE_SUPERVISOR')")
    public List<ExpenseEntity> getAllExpenses() {
        return shiftService.getAllExpenses();
    }
}