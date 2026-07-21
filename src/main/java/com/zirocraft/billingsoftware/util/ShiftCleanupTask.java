package com.zirocraft.billingsoftware.util;

import com.zirocraft.billingsoftware.entity.OrderEntity;
import com.zirocraft.billingsoftware.entity.ShiftEntity;
import com.zirocraft.billingsoftware.entity.enums.*;
import com.zirocraft.billingsoftware.repository.OrderRepository;
import com.zirocraft.billingsoftware.repository.ShiftRepository;
import com.zirocraft.billingsoftware.service.impl.OrderServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ShiftCleanupTask {

    private final ShiftRepository shiftRepository;
    private final OrderRepository orderRepository;
    private final OrderServiceImpl orderService;

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void autoCloseExpiredShifts() {
        log.info("[ZIRO-LOG] Patroli shift menggantung dimulai...");

        List<ShiftEntity> openShifts = shiftRepository.findByStatusAndDeletedAtOrderByEndTimeDesc(ShiftStatus.OPEN, 0L);

        long currentTime = System.currentTimeMillis();

        for (ShiftEntity shift : openShifts) {
            long hoursOpen = (currentTime - shift.getStartTime()) / (1000 * 60 * 60);

            if (hoursOpen >= 12) {
                log.warn("[AUTO-CLOSE] Shift ID {} terbuka > 12 jam. Menutup...", shift.getId());

                // FIX SINKRONISASI: Pakai OrderStatus.ACTIVE!
                List<OrderEntity> pendingOrders = orderRepository.findByOrderStatusAndDeletedAtOrderByCreatedAtDesc(OrderStatus.ACTIVE, 0L)
                        .stream().filter(o -> o.getShift().getId().equals(shift.getId())).toList();

                for (OrderEntity order : pendingOrders) {
                    orderService.payPendingOrder(order.getId(), "CASH", "admin@gmail.com");
                }

                shift.setStatus(ShiftStatus.CLOSED);
                shift.setEndTime(currentTime);
                shift.setActualBalance(BigDecimal.ZERO);
                shiftRepository.save(shift);
            }
        }
    }
}