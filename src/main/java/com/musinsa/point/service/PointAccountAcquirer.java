package com.musinsa.point.service;

import com.musinsa.point.entity.PointAccount;
import com.musinsa.point.repository.PointAccountRepository;
import java.time.Clock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class PointAccountAcquirer {

    private static final Logger log = LoggerFactory.getLogger(PointAccountAcquirer.class);

    private final PointAccountRepository pointAccountRepository;
    private final Clock clock;
    private final TransactionTemplate createAccountTransactionTemplate;

    public PointAccountAcquirer(
            PointAccountRepository pointAccountRepository,
            PlatformTransactionManager transactionManager,
            Clock clock
    ) {
        this.pointAccountRepository = pointAccountRepository;
        this.clock = clock;
        this.createAccountTransactionTemplate = new TransactionTemplate(transactionManager);
        this.createAccountTransactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    public PointAccount getOrCreateLocked(String userId) {
        return pointAccountRepository.findByUserIdForUpdate(userId)
                .orElseGet(() -> createAndFindLocked(userId));
    }

    private PointAccount createAndFindLocked(String userId) {
        try {
            createAccountTransactionTemplate.executeWithoutResult(
                    status -> pointAccountRepository.saveAndFlush(PointAccount.create(userId, clock.instant()))
            );
        } catch (DataIntegrityViolationException ignored) {
            log.debug("Lost concurrent point account creation race. userId={}", userId);
        }

        return pointAccountRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new IllegalStateException("Point account not found after create attempt: " + userId));
    }
}
