package com.musinsa.point.service;

import com.musinsa.point.config.PointPolicyProperties;
import com.musinsa.point.dto.AccrueRequest;
import com.musinsa.point.dto.AccrueResponse;
import com.musinsa.point.entity.LotType;
import com.musinsa.point.entity.PointAccount;
import com.musinsa.point.entity.PointLot;
import com.musinsa.point.entity.PointTransaction;
import com.musinsa.point.entity.TransactionType;
import com.musinsa.point.exception.BusinessException;
import com.musinsa.point.exception.ErrorCode;
import com.musinsa.point.provider.PointKeyGenerator;
import com.musinsa.point.repository.PointLotRepository;
import com.musinsa.point.repository.PointTransactionRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PointAccrueService {

    private final PointAccountAcquirer pointAccountAcquirer;
    private final PointLotRepository pointLotRepository;
    private final PointTransactionRepository pointTransactionRepository;
    private final PointPolicyProperties pointPolicyProperties;
    private final PointKeyGenerator pointKeyGenerator;
    private final Clock clock;

    public PointAccrueService(
            PointAccountAcquirer pointAccountAcquirer,
            PointLotRepository pointLotRepository,
            PointTransactionRepository pointTransactionRepository,
            PointPolicyProperties pointPolicyProperties,
            PointKeyGenerator pointKeyGenerator,
            Clock clock
    ) {
        this.pointAccountAcquirer = pointAccountAcquirer;
        this.pointLotRepository = pointLotRepository;
        this.pointTransactionRepository = pointTransactionRepository;
        this.pointPolicyProperties = pointPolicyProperties;
        this.pointKeyGenerator = pointKeyGenerator;
        this.clock = clock;
    }

    public AccrueResponse accrue(AccrueRequest request) {
        validateAmount(request.amount());
        int expiryDays = resolveExpiryDays(request.expiryDays());

        PointAccount account = pointAccountAcquirer.getOrCreateLocked(request.userId());
        Instant now = clock.instant();
        long currentBalance = pointLotRepository.sumUsableAmount(account.getId(), now);
        long totalBalance = currentBalance + request.amount();
        validateHoldingLimit(totalBalance);

        String pointKey = pointKeyGenerator.generate();
        LotType type = request.manual() ? LotType.MANUAL : LotType.NORMAL;
        Instant expiresAt = now.plus(Duration.ofDays(expiryDays));
        PointLot lot = PointLot.createAccrual(pointKey, account, type, request.amount(), expiresAt, now);

        pointLotRepository.save(lot);
        pointTransactionRepository.save(new PointTransaction(
                pointKey,
                account,
                TransactionType.ACCRUE,
                request.amount(),
                null,
                null,
                now
        ));

        return new AccrueResponse(pointKey, request.amount(), type, expiresAt, totalBalance);
    }

    private void validateAmount(long amount) {
        if (amount < pointPolicyProperties.minAccruePerTx() || amount > pointPolicyProperties.maxAccruePerTx()) {
            throw new BusinessException(
                    ErrorCode.ACCRUE_AMOUNT_INVALID,
                    "Accrue amount must be between %d and %d"
                            .formatted(pointPolicyProperties.minAccruePerTx(), pointPolicyProperties.maxAccruePerTx())
            );
        }
    }

    private int resolveExpiryDays(Integer expiryDays) {
        int resolvedExpiryDays = expiryDays == null ? pointPolicyProperties.defaultExpiryDays() : expiryDays;
        if (resolvedExpiryDays < pointPolicyProperties.minExpiryDays()
                || resolvedExpiryDays > pointPolicyProperties.maxExpiryDays()) {
            throw new BusinessException(
                    ErrorCode.EXPIRY_DAYS_INVALID,
                    "Expiry days must be between %d and %d"
                            .formatted(pointPolicyProperties.minExpiryDays(), pointPolicyProperties.maxExpiryDays())
            );
        }
        return resolvedExpiryDays;
    }

    private void validateHoldingLimit(long totalBalance) {
        if (totalBalance > pointPolicyProperties.maxHoldingPerUser()) {
            throw new BusinessException(
                    ErrorCode.HOLDING_LIMIT_EXCEEDED,
                    "Holding limit exceeded: max %d".formatted(pointPolicyProperties.maxHoldingPerUser())
            );
        }
    }
}
