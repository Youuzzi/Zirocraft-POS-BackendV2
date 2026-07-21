package com.zirocraft.billingsoftware.event;

import com.zirocraft.billingsoftware.service.impl.AuditServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate; // Sekarang sudah ada!
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final AuditServiceImpl auditService;
    private final SimpMessagingTemplate messagingTemplate;

    @Async
    @EventListener
    public void handleOrderEvent(OrderEvent event) {
        log.info("[BLACKBOX] Merekam aktivitas: {} pada nota {}", event.getAction(), event.getOrderNumber());

        // 1. TETAP JALANKAN LOGIKA MATANG BAPAK (Audit)
        auditService.log(
                event.getEmail(),
                event.getAction(),
                event.getOrderNumber(),
                event.getDetails(),
                event.getTerminalId() != null ? event.getTerminalId() : "SYSTEM"
        );

        // 2. BROADCAST KE KDS
        if (event.getAction().equals("CREATE_ORDER") || event.getAction().equals("UPDATE_ORDER")) {
            log.info("[KDS-PUSH] Pesanan dikirim ke Dapur: {}", event.getOrderNumber());
            messagingTemplate.convertAndSend("/topic/kitchen", event);
        }
    }
}