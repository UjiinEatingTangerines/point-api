package com.musinsa.point.service;

import com.musinsa.point.config.PointPolicyProperties;
import com.musinsa.point.dto.UseCancelRequest;
import com.musinsa.point.dto.UseCancelResponse;
import com.musinsa.point.dto.UseCancelResponse.ReissueResponse;
import com.musinsa.point.dto.UseCancelResponse.RestorationResponse;
import com.musinsa.point.entity.PointAccount;
import com.musinsa.point.entity.PointLot;
import com.musinsa.point.entity.PointTransaction;
import com.musinsa.point.entity.PointUsageDetail;
import com.musinsa.point.entity.TransactionType;
import com.musinsa.point.exception.BusinessException;
import com.musinsa.point.exception.ErrorCode;
import com.musinsa.point.policy.RestoreAllocator;
import com.musinsa.point.policy.RestoreAllocator.RestoreAllocation;
import com.musinsa.point.provider.PointKeyGenerator;
import com.musinsa.point.repository.PointAccountRepository;
import com.musinsa.point.repository.PointLotRepository;
import com.musinsa.point.repository.PointTransactionRepository;
import com.musinsa.point.repository.PointUsageDetailRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PointUseCancelService {

    private final PointTransactionRepository pointTransactionRepository;
    private final PointAccountRepository pointAccountRepository;
    private final PointUsageDetailRepository pointUsageDetailRepository;
    private final PointLotRepository pointLotRepository;
    private final PointKeyGenerator pointKeyGenerator;
    private final PointPolicyProperties pointPolicyProperties;
    private final Clock clock;
    private final RestoreAllocator restoreAllocator = new RestoreAllocator();

    public PointUseCancelService(
            PointTransactionRepository pointTransactionRepository,
            PointAccountRepository pointAccountRepository,
            PointUsageDetailRepository pointUsageDetailRepository,
            PointLotRepository pointLotRepository,
            PointKeyGenerator pointKeyGenerator,
            PointPolicyProperties pointPolicyProperties,
            Clock clock
    ) {
        this.pointTransactionRepository = pointTransactionRepository;
        this.pointAccountRepository = pointAccountRepository;
        this.pointUsageDetailRepository = pointUsageDetailRepository;
        this.pointLotRepository = pointLotRepository;
        this.pointKeyGenerator = pointKeyGenerator;
        this.pointPolicyProperties = pointPolicyProperties;
        this.clock = clock;
    }

    public UseCancelResponse cancel(String pointKey, UseCancelRequest request) {
        validateAmount(request.cancelAmount());

        Long accountId = pointTransactionRepository.findAccountIdByUsePointKey(pointKey)
                .orElseThrow(() -> pointKeyNotFound(pointKey));
        PointAccount account = pointAccountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> pointKeyNotFound(pointKey));
        Instant now = clock.instant();
        List<PointUsageDetail> details = pointUsageDetailRepository.findByUseTxKeyOrderBySeqAsc(pointKey);

        long cancellable = restoreAllocator.cancellableAmount(details);
        validateCancellableAmount(cancellable, request.cancelAmount());
        List<RestoreAllocation> plan = restoreAllocator.allocate(request.cancelAmount(), details, now);

        long reissueSum = applyPlan(plan, now);
        String cancelPointKey = pointKeyGenerator.generate();
        saveUseCancelTransaction(cancelPointKey, account, request.cancelAmount(), pointKey, now);
        ReissueResponse reissue = createReissueIfNeeded(reissueSum, cancelPointKey, account, now);
        long totalBalance = pointLotRepository.sumUsableAmount(accountId, now);

        return new UseCancelResponse(
                cancelPointKey,
                request.cancelAmount(),
                restorations(plan),
                reissue,
                cancellable - request.cancelAmount(),
                totalBalance
        );
    }

    private void validateAmount(long amount) {
        if (amount <= 0) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Cancel amount must be positive: " + amount);
        }
    }

    private void validateCancellableAmount(long cancellable, long cancelAmount) {
        if (cancelAmount > cancellable) {
            throw new BusinessException(
                    ErrorCode.USE_CANCEL_AMOUNT_EXCEEDS,
                    "Use cancel amount exceeds cancellable amount: cancellable %d, request %d"
                            .formatted(cancellable, cancelAmount)
            );
        }
    }

    private long applyPlan(List<RestoreAllocation> plan, Instant now) {
        long reissueSum = 0;
        for (RestoreAllocation allocation : plan) {
            if (allocation.expired()) {
                reissueSum += allocation.amount();
            } else {
                allocation.detail().getLot().restore(allocation.amount(), now);
            }
            allocation.detail().increaseCancelled(allocation.amount(), now);
        }
        return reissueSum;
    }

    private void saveUseCancelTransaction(
            String cancelPointKey,
            PointAccount account,
            long cancelAmount,
            String usePointKey,
            Instant now
    ) {
        pointTransactionRepository.save(new PointTransaction(
                cancelPointKey,
                account,
                TransactionType.USE_CANCEL,
                cancelAmount,
                null,
                usePointKey,
                now
        ));
    }

    private ReissueResponse createReissueIfNeeded(
            long reissueSum,
            String cancelPointKey,
            PointAccount account,
            Instant now
    ) {
        if (reissueSum == 0) {
            return null;
        }

        String reissueKey = pointKeyGenerator.generate();
        Instant expiresAt = now.plus(Duration.ofDays(pointPolicyProperties.defaultExpiryDays()));
        PointLot reissueLot = PointLot.createReissue(reissueKey, account, reissueSum, expiresAt, cancelPointKey, now);
        pointLotRepository.save(reissueLot);
        pointTransactionRepository.save(new PointTransaction(
                reissueKey,
                account,
                TransactionType.REISSUE,
                reissueSum,
                null,
                cancelPointKey,
                now
        ));
        return new ReissueResponse(reissueKey, reissueSum, expiresAt);
    }

    private List<RestorationResponse> restorations(List<RestoreAllocation> plan) {
        List<RestorationResponse> restorations = new ArrayList<>();
        for (RestoreAllocation allocation : plan) {
            PointUsageDetail detail = allocation.detail();
            restorations.add(new RestorationResponse(
                    detail.getLot().getPointKey(),
                    allocation.amount(),
                    allocation.expired()
            ));
        }
        return restorations;
    }

    private BusinessException pointKeyNotFound(String pointKey) {
        return new BusinessException(ErrorCode.POINT_KEY_NOT_FOUND, "Point key not found: " + pointKey);
    }
}
