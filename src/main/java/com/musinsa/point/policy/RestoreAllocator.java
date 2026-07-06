package com.musinsa.point.policy;

import com.musinsa.point.entity.LotStatus;
import com.musinsa.point.entity.PointLot;
import com.musinsa.point.entity.PointUsageDetail;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class RestoreAllocator {

    public List<RestoreAllocation> allocate(long cancelAmount, List<PointUsageDetail> details, Instant now) {
        validatePositiveAmount(cancelAmount);

        long cancellableAmount = cancellableAmount(details);
        if (cancelAmount > cancellableAmount) {
            throw new IllegalArgumentException(
                    "Cancel amount exceeds cancellable amount: cancellable %d, request %d"
                            .formatted(cancellableAmount, cancelAmount)
            );
        }

        List<RestoreAllocation> allocations = new ArrayList<>();
        long remainingToAllocate = cancelAmount;
        for (PointUsageDetail detail : details) {
            if (remainingToAllocate == 0) {
                break;
            }

            long take = Math.min(detail.remainingCancellable(), remainingToAllocate);
            if (take <= 0) {
                continue;
            }

            allocations.add(new RestoreAllocation(detail, take, isExpired(detail.getLot(), now)));
            remainingToAllocate -= take;
        }
        return allocations;
    }

    public long cancellableAmount(List<PointUsageDetail> details) {
        return details.stream()
                .mapToLong(PointUsageDetail::remainingCancellable)
                .sum();
    }

    private void validatePositiveAmount(long cancelAmount) {
        if (cancelAmount <= 0) {
            throw new IllegalArgumentException("Cancel amount must be positive: " + cancelAmount);
        }
    }

    private boolean isExpired(PointLot lot, Instant now) {
        return lot.getStatus() == LotStatus.CANCELLED || !lot.getExpiresAt().isAfter(now);
    }

    public record RestoreAllocation(
            PointUsageDetail detail,
            long amount,
            boolean expired
    ) {
    }
}
