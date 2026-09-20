package com.zirocraft.billingsoftware.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * OrderEvent: Event saat operasi order terjadi.
 * - Membawa field storeId untuk propagasi konteks ke thread asinkron (@Async).
 * - Menyediakan konstruktor kompatibilitas lama (backward compatibility) jika storeId tidak dikirim.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class OrderEvent {
    private String email;
    private String action;
    private String orderNumber;
    private String details;
    private String terminalId;
    private Long storeId;

    public OrderEvent(String email, String action, String orderNumber, String details, String terminalId) {
        this.email = email;
        this.action = action;
        this.orderNumber = orderNumber;
        this.details = details;
        this.terminalId = terminalId;
        this.storeId = null;
    }
}