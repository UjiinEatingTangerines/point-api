package com.musinsa.point.dto;

import com.musinsa.point.entity.LotType;
import java.time.Instant;

public record AccrueResponse(
        String pointKey,
        long amount,
        LotType type,
        Instant expiresAt,
        long totalBalance
) {
}
