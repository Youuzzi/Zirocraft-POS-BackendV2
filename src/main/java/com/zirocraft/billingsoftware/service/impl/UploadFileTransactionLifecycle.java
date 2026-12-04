package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.service.FileUploadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Coordinates legacy filesystem cleanup with the outcome of the surrounding database transaction.
 * Filesystem work is not transactional; callbacks reduce ordinary rollback damage but are not durable.
 */
@Slf4j
final class UploadFileTransactionLifecycle {
    private UploadFileTransactionLifecycle() {
    }

    static void deleteOnRollback(FileUploadService uploads, String imageUrl) {
        register(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    deleteSafely(uploads, imageUrl, "rollback");
                }
            }
        });
    }

    static void deleteAfterCommit(FileUploadService uploads, String imageUrl) {
        register(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                deleteSafely(uploads, imageUrl, "after-commit");
            }
        });
    }

    private static void deleteSafely(FileUploadService uploads, String imageUrl, String phase) {
        try {
            if (!uploads.deleteFile(imageUrl)) {
                log.warn("Media cleanup did not complete during {} for URL {}", phase, imageUrl);
            }
        } catch (RuntimeException exception) {
            // Cleanup must not mask the already-decided database transaction outcome.
            log.error("Media cleanup threw during {} for URL {}", phase, imageUrl, exception);
        }
    }

    private static void register(TransactionSynchronization synchronization) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException("Media file lifecycle requires an active transaction synchronization");
        }
        TransactionSynchronizationManager.registerSynchronization(synchronization);
    }
}
