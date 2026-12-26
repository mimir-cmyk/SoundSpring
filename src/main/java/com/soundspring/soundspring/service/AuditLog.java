package com.soundspring.soundspring.service;

import org.slf4j.Logger;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

final class AuditLog {
    private AuditLog() { }
    static void committed(Logger logger, String event, Object... ids) {
        Object[] snapshot = ids.clone();
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { logger.info(event, snapshot); }
            });
        } else { logger.info(event, snapshot); }
    }
}
