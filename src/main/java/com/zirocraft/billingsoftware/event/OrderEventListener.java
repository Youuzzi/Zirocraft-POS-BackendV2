package com.zirocraft.billingsoftware.event;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.exception.MissingStoreContextException;
import com.zirocraft.billingsoftware.service.impl.AuditServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * OrderEventListener: Handler event asinkron untuk operasi order.
 * - Menerima storeId dari OrderEvent dan menetapkannya ke StoreContext di thread @Async baru.
 * - Melakukan pencatatan audit dan penyiaran pesan WebSocket (KDS) dalam scope toko yang sesuai.
 * - Memastikan pembersihan konteks di blok finally untuk menghindari kebocoran ThreadLocal.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventListener {

    private final AuditServiceImpl auditService;
    private final SimpMessagingTemplate messagingTemplate;

    @Async
    @EventListener
    public void handleOrderEvent(OrderEvent event) {
        if (event.getStoreId() == null) {
            log.warn("[PHASE-1] OrderEvent missing storeId. Cannot process in async context. Event: {}",
                    event.getOrderNumber());
            return;
        }

        try {
            StoreContext.setScope(event.getStoreId());
            log.debug("[PHASE-1-ASYNC] Processing event in explicit store scope: {}", event.getStoreId());

            auditService.log(
                    event.getEmail(),
                    event.getAction(),
                    event.getOrderNumber(),
                    event.getDetails(),
                    event.getTerminalId() != null ? event.getTerminalId() : "SYSTEM"
            );

            if (event.getAction().equals("CREATE_ORDER") || event.getAction().equals("UPDATE_ORDER")) {
                log.debug("[PHASE-1-KDS] Broadcasting to kitchen for order: {}", event.getOrderNumber());
                messagingTemplate.convertAndSend("/topic/kitchen", event);
            }

        } catch (MissingStoreContextException e) {
            log.error("[PHASE-1-ASYNC] Failed to set store context for event {}: {}",
                    event.getOrderNumber(), e.getMessage());
        } finally {
            StoreContext.clear();
        }
    }
}