package com.musinsa.point.dto;

public record AccrueCancelResponse(
        String cancelPointKey,
        long cancelledAmount,
        long totalBalance
) {
}
