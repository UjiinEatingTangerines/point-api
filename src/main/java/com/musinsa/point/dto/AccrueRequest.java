package com.musinsa.point.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record AccrueRequest(
        @NotBlank String userId,
        @Positive long amount,
        Integer expiryDays,
        boolean manual
) {
}
