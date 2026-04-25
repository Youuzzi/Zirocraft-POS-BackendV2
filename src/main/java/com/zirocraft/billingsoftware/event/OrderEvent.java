package com.zirocraft.billingsoftware.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class OrderEvent {
    private String email;
    private String action;
    private String orderNumber;
    private String details;
    private String terminalId;
}