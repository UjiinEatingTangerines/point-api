package com.musinsa.point.dto;

import java.time.Instant;
import java.util.List;

public record UseCancelResponse(
        String cancelPointKey,
        long cancelledAmount,
        List<RestorationResponse> restorations,
        ReissueResponse reissue,
        long remainingCancellable,
        long totalBalance
) {

    public record RestorationResponse(
            String lotPointKey,
            long amount,
            boolean expired
    ) {
    }

    public record ReissueResponse(
            String pointKey,
            long amount,
            Instant expiresAt
    ) {
    }
}
