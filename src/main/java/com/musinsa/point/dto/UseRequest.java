package com.musinsa.point.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record UseRequest(
        @NotBlank String userId,
        @Positive long amount,
        @NotBlank String orderNo
) {
}
