package com.musinsa.point.service;

import com.musinsa.point.dto.AccrueCancelResponse;
import com.musinsa.point.entity.LotStatus;
import com.musinsa.point.entity.LotType;
import com.musinsa.point.entity.PointAccount;
import com.musinsa.point.entity.PointLot;
import com.musinsa.point.entity.PointTransaction;
import com.musinsa.point.entity.TransactionType;
import com.musinsa.point.exception.BusinessException;
import com.musinsa.point.exception.ErrorCode;
import com.musinsa.point.provider.PointKeyGenerator;
import com.musinsa.point.repository.PointAccountRepository;
import com.musinsa.point.repository.PointLotRepository;
import com.musinsa.point.repository.PointTransactionRepository;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PointAccrueCancelService {

    private final PointLotRepository pointLotRepository;
    private final PointAccountRepository pointAccountRepository;
    private final PointTransactionRepository pointTransactionRepository;
    private final PointKeyGenerator pointKeyGenerator;
    private final Clock clock;

    public PointAccrueCancelService(
            PointLotRepository pointLotRepository,
            PointAccountRepository pointAccountRepository,
            PointTransactionRepository pointTransactionRepository,
            PointKeyGenerator pointKeyGenerator,
            Clock clock
    ) {
        this.pointLotRepository = pointLotRepository;
        this.pointAccountRepository = pointAccountRepository;
        this.pointTransactionRepository = pointTransactionRepository;
        this.pointKeyGenerator = pointKeyGenerator;
        this.clock = clock;
    }

    public AccrueCancelResponse cancel(String pointKey) {
        Long accountId = pointLotRepository.findAccountIdByPointKey(pointKey)
                .orElseThrow(() -> pointKeyNotFound(pointKey));
        PointAccount account = pointAccountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> pointKeyNotFound(pointKey));
        PointLot lot = pointLotRepository.findByPointKey(pointKey)
                .orElseThrow(() -> pointKeyNotFound(pointKey));
        validateCancellable(lot);

        Instant now = clock.instant();
        lot.cancel(now);

        String cancelPointKey = pointKeyGenerator.generate();
        pointTransactionRepository.save(new PointTransaction(
                cancelPointKey,
                account,
                TransactionType.ACCRUE_CANCEL,
                lot.getOriginalAmount(),
                null,
                pointKey,
                now
        ));
        long totalBalance = pointLotRepository.sumUsableAmount(accountId, now);

        return new AccrueCancelResponse(
                cancelPointKey,
                lot.getOriginalAmount(),
                totalBalance
        );
    }

    private void validateCancellable(PointLot lot) {
        if (lot.getStatus() != LotStatus.ACTIVE) {
            throw accrueCancelNotAllowed("Accrual is already cancelled");
        }
        if (lot.getType() == LotType.REISSUE) {
            throw accrueCancelNotAllowed("Reissue lot cannot be cancelled");
        }
        if (lot.hasBeenUsed()) {
            throw accrueCancelNotAllowed("Used accrual cannot be cancelled");
        }
    }

    private BusinessException pointKeyNotFound(String pointKey) {
        return new BusinessException(ErrorCode.POINT_KEY_NOT_FOUND, "Point key not found: " + pointKey);
    }

    private BusinessException accrueCancelNotAllowed(String message) {
        return new BusinessException(ErrorCode.ACCRUE_CANCEL_NOT_ALLOWED, message);
    }
}
