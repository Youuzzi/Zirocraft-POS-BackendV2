package com.zirocraft.billingsoftware.controller;

import com.zirocraft.billingsoftware.entity.ExpenseEntity;
import com.zirocraft.billingsoftware.entity.ShiftEntity;
import com.zirocraft.billingsoftware.service.impl.ShiftServiceImpl;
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
public class ShiftController {

    private final ShiftServiceImpl shiftService;

    // Bisa diakses oleh siapapun yang login, asalkan ID miliknya sendiri (Proteksi IDOR)
    @GetMapping("/current/{userId}")
    public ShiftEntity getCurrent(@PathVariable String userId, Principal principal) {
        if (!userId.equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Dilarang mengakses data sesi user lain!");
        }
        return shiftService.getCurrentShift(userId).orElse(null);
    }

    /**
     * PHASE 1: Extract authenticated user as shift opener
     * Client TIDAK boleh supply userId untuk openShift
     */
    @PostMapping("/open")
    public ShiftEntity open(@RequestBody Map<String, Object> payload,
                            Authentication auth) {
        String email = auth.getName();
        BigDecimal amount = new BigDecimal(payload.get("openingBalance").toString());
        return shiftService.openShift(email, amount);
    }

    /**
     * PHASE 1: Extract authenticated user for expense creation
     * Client TIDAK boleh supply userId untuk addExpense
     */
    @PostMapping("/expense")
    public ExpenseEntity addExpense(@RequestBody Map<String, Object> payload,
                                    Authentication auth) {
        Long shiftId = Long.valueOf(payload.get("shiftId").toString());
        String desc = payload.get("description").toString();
        BigDecimal amount = new BigDecimal(payload.get("amount").toString());
        String email = auth.getName();

        return shiftService.addExpense(shiftId, desc, amount, email);
    }

    /**
     * PHASE 1: Extract authenticated user as shift closer
     * Ensure closedBy is set to authenticated user
     */
    @PostMapping("/close")
    public ShiftEntity close(@RequestBody Map<String, Object> payload,
                             Authentication auth) {
        Long shiftId = Long.valueOf(payload.get("shiftId").toString());
        BigDecimal actualCash = new BigDecimal(payload.get("actualBalance").toString());
        String email = auth.getName();
        return shiftService.closeShift(shiftId, actualCash, email);
    }

    // RIWAYAT SHIFT: Boleh diliat Manager (Admin) dan Owner
    @GetMapping("/history")
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_ADMIN')")
    public List<ShiftEntity> getShiftHistory() {
        return shiftService.getClosedShifts();
    }

    // LOG PENGELUARAN: SEKARANG BISA DILIHAT OLEH USER/KASIR UNTUK KEBUTUHAN DASHBOARD
    @GetMapping("/expenses/all")
    // UPDATE LOGIKA: Menambahkan 'ROLE_USER' ke dalam list otoritas agar Access Denied hilang
    @PreAuthorize("hasAnyAuthority('ROLE_OWNER', 'ROLE_ADMIN', 'ROLE_USER')")
    public List<ExpenseEntity> getAllExpenses() {
        return shiftService.getAllExpenses();
    }
}