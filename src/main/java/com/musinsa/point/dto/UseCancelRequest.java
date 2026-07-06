package com.musinsa.point.dto;

import jakarta.validation.constraints.Positive;

public record UseCancelRequest(
        @Positive long cancelAmount
) {
}
