package com.musinsa.point.service;

import com.musinsa.point.dto.UseRequest;
import com.musinsa.point.dto.UseResponse;
import com.musinsa.point.dto.UseResponse.UseDetailResponse;
import com.musinsa.point.entity.PointAccount;
import com.musinsa.point.entity.PointLot;
import com.musinsa.point.entity.PointTransaction;
import com.musinsa.point.entity.PointUsageDetail;
import com.musinsa.point.entity.TransactionType;
import com.musinsa.point.exception.BusinessException;
import com.musinsa.point.exception.ErrorCode;
import com.musinsa.point.policy.UsageAllocator;
import com.musinsa.point.policy.UsageAllocator.UsageAllocation;
import com.musinsa.point.policy.UsagePriorityPolicy;
import com.musinsa.point.provider.PointKeyGenerator;
import com.musinsa.point.repository.PointAccountRepository;
import com.musinsa.point.repository.PointLotRepository;
import com.musinsa.point.repository.PointTransactionRepository;
import com.musinsa.point.repository.PointUsageDetailRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PointUseService {

    private static final long INITIAL_CANCELLED_AMOUNT = 0L;

    private final PointAccountRepository pointAccountRepository;
    private final PointLotRepository pointLotRepository;
    private final PointUsageDetailRepository pointUsageDetailRepository;
    private final PointTransactionRepository pointTransactionRepository;
    private final PointKeyGenerator pointKeyGenerator;
    private final Clock clock;
    private final UsagePriorityPolicy usagePriorityPolicy = new UsagePriorityPolicy();
    private final UsageAllocator usageAllocator = new UsageAllocator();

    public PointUseService(
            PointAccountRepository pointAccountRepository,
            PointLotRepository pointLotRepository,
            PointUsageDetailRepository pointUsageDetailRepository,
            PointTransactionRepository pointTransactionRepository,
            PointKeyGenerator pointKeyGenerator,
            Clock clock
    ) {
        this.pointAccountRepository = pointAccountRepository;
        this.pointLotRepository = pointLotRepository;
        this.pointUsageDetailRepository = pointUsageDetailRepository;
        this.pointTransactionRepository = pointTransactionRepository;
        this.pointKeyGenerator = pointKeyGenerator;
        this.clock = clock;
    }

    public UseResponse use(UseRequest request) {
        validateAmount(request.amount());

        PointAccount account = pointAccountRepository.findByUserIdForUpdate(request.userId())
                .orElseThrow(() -> insufficientBalance(0, request.amount()));
        Instant now = clock.instant();
        List<PointLot> lots = pointLotRepository.findUsableLots(account.getId(), now);
        long totalBalance = totalRemaining(lots);
        validateEnoughBalance(totalBalance, request.amount());

        List<PointLot> sortedLots = usagePriorityPolicy.sortByPriority(lots);
        List<UsageAllocation> allocations = usageAllocator.allocate(request.amount(), sortedLots);

        String useKey = pointKeyGenerator.generate();
        List<UseDetailResponse> details = applyAllocations(useKey, request.orderNo(), allocations, now);
        saveTransaction(useKey, account, request.amount(), request.orderNo(), now);

        return new UseResponse(useKey, request.orderNo(), request.amount(), details, totalBalance - request.amount());
    }

    private void validateAmount(long amount) {
        if (amount <= 0) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Usage amount must be positive: " + amount);
        }
    }

    private long totalRemaining(List<PointLot> lots) {
        return lots.stream()
                .mapToLong(PointLot::getRemainingAmount)
                .sum();
    }

    private void validateEnoughBalance(long totalBalance, long amount) {
        if (totalBalance < amount) {
            throw insufficientBalance(totalBalance, amount);
        }
    }

    private List<UseDetailResponse> applyAllocations(
            String useKey,
            String orderNo,
            List<UsageAllocation> allocations,
            Instant now
    ) {
        List<UseDetailResponse> details = new ArrayList<>();
        for (UsageAllocation allocation : allocations) {
            details.add(applyAllocation(useKey, orderNo, allocation, now));
        }
        return details;
    }

    private UseDetailResponse applyAllocation(String useKey, String orderNo, UsageAllocation allocation, Instant now) {
        PointLot lot = allocation.lot();
        lot.deduct(allocation.amount(), now);
        pointUsageDetailRepository.save(new PointUsageDetail(
                useKey,
                lot,
                orderNo,
                allocation.amount(),
                INITIAL_CANCELLED_AMOUNT,
                allocation.seq(),
                now,
                now
        ));
        return new UseDetailResponse(lot.getPointKey(), allocation.amount());
    }

    private void saveTransaction(String useKey, PointAccount account, long amount, String orderNo, Instant now) {
        pointTransactionRepository.save(new PointTransaction(
                useKey,
                account,
                TransactionType.USE,
                amount,
                orderNo,
                null,
                now
        ));
    }

    private BusinessException insufficientBalance(long totalBalance, long amount) {
        return new BusinessException(
                ErrorCode.INSUFFICIENT_POINT_BALANCE,
                "Insufficient point balance: total %d, request %d".formatted(totalBalance, amount)
        );
    }
}
