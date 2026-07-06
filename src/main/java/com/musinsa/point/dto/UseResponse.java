package com.musinsa.point.dto;

import java.util.List;

public record UseResponse(
        String pointKey,
        String orderNo,
        long usedAmount,
        List<UseDetailResponse> details,
        long totalBalance
) {

    public record UseDetailResponse(
            String lotPointKey,
            long amount
    ) {
    }
}
