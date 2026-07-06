package com.musinsa.point.dto;

import com.musinsa.point.entity.LotType;
import java.time.Instant;
import java.util.List;

public record BalanceResponse(
        String userId,
        long totalBalance,
        List<LotBalanceResponse> lots
) {

    public record LotBalanceResponse(
            String pointKey,
            LotType type,
            long remainingAmount,
            Instant expiresAt
    ) {
    }
}
