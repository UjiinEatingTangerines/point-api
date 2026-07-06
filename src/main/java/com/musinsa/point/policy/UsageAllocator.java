package com.musinsa.point.policy;

import com.musinsa.point.entity.PointLot;
import java.util.ArrayList;
import java.util.List;

public class UsageAllocator {

    public List<UsageAllocation> allocate(long amount, List<PointLot> sortedLots) {
        validatePositiveAmount(amount);

        long totalRemaining = totalRemaining(sortedLots);
        if (totalRemaining < amount) {
            throw new IllegalArgumentException(
                    "Insufficient remaining amount: total %d, request %d".formatted(totalRemaining, amount)
            );
        }

        List<UsageAllocation> allocations = new ArrayList<>();
        long remainingToAllocate = amount;
        int seq = 1;
        for (PointLot lot : sortedLots) {
            if (remainingToAllocate == 0) {
                break;
            }

            long take = Math.min(lot.getRemainingAmount(), remainingToAllocate);
            if (take <= 0) {
                continue;
            }

            allocations.add(new UsageAllocation(lot, take, seq));
            remainingToAllocate -= take;
            seq++;
        }
        return allocations;
    }

    private void validatePositiveAmount(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Usage amount must be positive: " + amount);
        }
    }

    private long totalRemaining(List<PointLot> lots) {
        return lots.stream()
                .mapToLong(PointLot::getRemainingAmount)
                .sum();
    }

    public record UsageAllocation(
            PointLot lot,
            long amount,
            int seq
    ) {
    }
}
