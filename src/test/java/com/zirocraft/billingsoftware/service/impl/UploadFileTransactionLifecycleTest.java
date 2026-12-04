package com.zirocraft.billingsoftware.service.impl;

import com.zirocraft.billingsoftware.service.FileUploadService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class UploadFileTransactionLifecycleTest {
    private final RecordingUploadService uploads = new RecordingUploadService();

    @AfterEach
    void clearTransactionSynchronization() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void newlyUploadedFileIsDeletedWhenDatabaseTransactionRollsBack() {
        TransactionSynchronizationManager.initSynchronization();
        UploadFileTransactionLifecycle.deleteOnRollback(uploads, "/uploads/new.png");
        synchronizations().forEach(sync -> sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
        assertThat(uploads.deletedUrls).containsExactly("/uploads/new.png");
    }

    @Test
    void newlyUploadedFileIsKeptWhenDatabaseTransactionCommits() {
        TransactionSynchronizationManager.initSynchronization();
        UploadFileTransactionLifecycle.deleteOnRollback(uploads, "/uploads/new.png");
        synchronizations().forEach(sync -> sync.afterCompletion(TransactionSynchronization.STATUS_COMMITTED));
        assertThat(uploads.deletedUrls).isEmpty();
    }

    @Test
    void replacedFileIsDeletedOnlyAfterDatabaseCommit() {
        TransactionSynchronizationManager.initSynchronization();
        UploadFileTransactionLifecycle.deleteAfterCommit(uploads, "/uploads/old.png");
        synchronizations().forEach(TransactionSynchronization::afterCommit);
        assertThat(uploads.deletedUrls).containsExactly("/uploads/old.png");
    }

    @Test
    void cleanupFailureDoesNotEscapeAndMaskTransactionCompletion() {
        uploads.throwOnDelete = true;
        TransactionSynchronizationManager.initSynchronization();
        UploadFileTransactionLifecycle.deleteAfterCommit(uploads, "/uploads/old.png");

        assertThatCode(() -> synchronizations().forEach(TransactionSynchronization::afterCommit))
                .doesNotThrowAnyException();
    }

    @Test
    void cleanupFalseResultDoesNotEscapeTransactionCompletion() {
        uploads.deleteResult = false;
        TransactionSynchronizationManager.initSynchronization();
        UploadFileTransactionLifecycle.deleteOnRollback(uploads, "/uploads/new.png");

        assertThatCode(() -> synchronizations().forEach(
                sync -> sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK)))
                .doesNotThrowAnyException();
    }

    private List<TransactionSynchronization> synchronizations() {
        return new ArrayList<>(TransactionSynchronizationManager.getSynchronizations());
    }

    private static final class RecordingUploadService implements FileUploadService {
        private final List<String> deletedUrls = new ArrayList<>();
        private boolean deleteResult = true;
        private boolean throwOnDelete;

        @Override
        public String uploadFile(org.springframework.web.multipart.MultipartFile file) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean deleteFile(String imgUrl) {
            deletedUrls.add(imgUrl);
            if (throwOnDelete) throw new IllegalStateException("simulated cleanup failure");
            return deleteResult;
        }
    }
}
