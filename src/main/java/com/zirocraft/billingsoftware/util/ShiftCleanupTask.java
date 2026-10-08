package com.zirocraft.billingsoftware.util;

import com.zirocraft.billingsoftware.config.StoreContext;
import com.zirocraft.billingsoftware.entity.ShiftEntity;
import com.zirocraft.billingsoftware.entity.StoreEntity;
import com.zirocraft.billingsoftware.entity.enums.ShiftStatus;
import com.zirocraft.billingsoftware.repository.ShiftRepository;
import com.zirocraft.billingsoftware.repository.StoreRepository;
import com.zirocraft.billingsoftware.service.impl.AuditServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ShiftCleanupTask: Background Job untuk deteksi shift menggantung (stale).
 * System-scoped: Mengiterasi seluruh toko aktif secara terisolasi per-store scope.
 * Hanya mendeteksi & mencatat audit log untuk shift > 12 jam (tidak melakukan auto-close / auto-pay).
 * Menjamin kebersihan ThreadLocal dengan memanggil StoreContext.clear() di blok finally.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ShiftCleanupTask {

    private final ShiftRepository shiftRepository;
    private final StoreRepository storeRepository;
    private final AuditServiceImpl auditService;

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void detectStaleShiftStatus() {
        log.info("[PHASE-1-SHIFT-CLEANUP] Patroli shift stale dimulai (system-scoped enumeration)...");

        List<StoreEntity> stores = storeRepository.findByDeletedAt(0L);
        log.info("[PHASE-1-SHIFT-CLEANUP] Found {} active stores to process", stores.size());

        long totalShiftsScanned = 0;
        long totalStalesDetected = 0;

        for (StoreEntity store : stores) {
            try {
                StoreContext.setScope(store.getId());
                log.debug("[PHASE-1-SHIFT-CLEANUP] Processing store {} (tenant: {})",
                        store.getId(), store.getTenantId());

                List<ShiftEntity> openShifts = shiftRepository
                        .findByStoreIdAndStatusAndDeletedAt(
                                store.getId(),
                                ShiftStatus.OPEN,
                                0L
                        );

                totalShiftsScanned += openShifts.size();

                long currentTime = System.currentTimeMillis();

                for (ShiftEntity shift : openShifts) {
                    if (shift.getStartTime() == null) {
                        continue;
                    }

                    long hoursOpen = (currentTime - shift.getStartTime()) / (1000 * 60 * 60);

                    if (hoursOpen >= 12) {
                        totalStalesDetected++;
                        log.warn("[PHASE-1-SHIFT-CLEANUP-DETECT] Shift ID {} in store {} open > 12 hours ({}h)",
                                shift.getId(), store.getId(), hoursOpen);

                        auditService.log(
                                "SYSTEM",
                                "SHIFT_STALE_DETECTED",
                                "shift:" + shift.getId(),
                                "Shift open " + hoursOpen + " hours (>= 12h threshold). Phase 6: Define closure policy.",
                                "SHIFT_CLEANUP_TASK"
                        );
                    }
                }

            } catch (Exception e) {
                log.error("[PHASE-1-SHIFT-CLEANUP] Error processing store {}: {}",
                        store.getId(), e.getMessage(), e);

                auditService.log(
                        "SYSTEM",
                        "SHIFT_CLEANUP_ERROR",
                        "store:" + store.getId(),
                        "Error: " + e.getMessage(),
                        "SHIFT_CLEANUP_TASK"
                );

            } finally {
                StoreContext.clear();
            }
        }

        log.info("[PHASE-1-SHIFT-CLEANUP] Job complete. Scanned {} shifts, detected {} stale in {} stores",
                totalShiftsScanned, totalStalesDetected, stores.size());
    }
}