package com.khanh.job.transaction;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

public class TransactionHandler {

    private final Map<TransactionPropagation, TransactionTemplate> templates;

    public TransactionHandler(PlatformTransactionManager transactionManager) {

        this.templates = new EnumMap<>(TransactionPropagation.class);

        for (TransactionPropagation propagation : TransactionPropagation.values()) {
            TransactionTemplate template = new TransactionTemplate(transactionManager);

            template.setPropagationBehavior(propagation.getValue());

            templates.put(propagation, template);
        }
    }

    private TransactionTemplate getTransactionTemplate(TransactionPropagation propagation) {
        TransactionTemplate template = templates.get(propagation);

        if (template == null) {
            throw new IllegalArgumentException("Unsupported transaction propagation: " + propagation);
        }

        return template;
    }

    // Default REQUIRED
    public void executeWithoutResult(Consumer<TransactionStatus> action) {
        executeWithoutResult(action, TransactionPropagation.REQUIRED);
    }

    public <T> T execute(TransactionCallback<T> action) {
        return execute(action, TransactionPropagation.REQUIRED);
    }

    // Custom propagation
    public void executeWithoutResult(Consumer<TransactionStatus> action, TransactionPropagation propagation) {
        getTransactionTemplate(propagation).executeWithoutResult(action);
    }

    public <T> T execute(TransactionCallback<T> action, TransactionPropagation propagation) {
        return getTransactionTemplate(propagation).execute(action);
    }
}
