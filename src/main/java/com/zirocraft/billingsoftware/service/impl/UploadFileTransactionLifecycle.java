package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.service.FileUploadService;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Coordinates legacy filesystem cleanup with the outcome of the surrounding database transaction.
 * Filesystem work is not transactional; this helper avoids deleting committed references on rollback.
 */
final class UploadFileTransactionLifecycle {
    private UploadFileTransactionLifecycle() {
    }

    static void deleteOnRollback(FileUploadService uploads, String imageUrl) {
        register(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    uploads.deleteFile(imageUrl);
                }
            }
        });
    }

    static void deleteAfterCommit(FileUploadService uploads, String imageUrl) {
        register(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                uploads.deleteFile(imageUrl);
            }
        });
    }

    private static void register(TransactionSynchronization synchronization) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            throw new IllegalStateException("Media file lifecycle requires an active transaction synchronization");
        }
        TransactionSynchronizationManager.registerSynchronization(synchronization);
    }
}
