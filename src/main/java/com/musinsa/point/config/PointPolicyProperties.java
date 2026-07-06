package com.musinsa.point.config;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "point.policy")
public record PointPolicyProperties(
        @Min(1) long minAccruePerTx,
        @Min(1) long maxAccruePerTx,
        @Min(1) long maxHoldingPerUser,
        @Min(1) int defaultExpiryDays,
        @Min(1) int minExpiryDays,
        @Min(1) @Max(1824) int maxExpiryDays
) {

    @AssertTrue(message = "maxAccruePerTx must be greater than or equal to minAccruePerTx")
    public boolean isAccrueRangeValid() {
        return maxAccruePerTx >= minAccruePerTx;
    }

    @AssertTrue(message = "maxExpiryDays must be greater than or equal to minExpiryDays")
    public boolean isExpiryRangeValid() {
        return maxExpiryDays >= minExpiryDays;
    }

    @AssertTrue(message = "defaultExpiryDays must be within expiry range")
    public boolean isDefaultExpiryDaysValid() {
        return defaultExpiryDays >= minExpiryDays && defaultExpiryDays <= maxExpiryDays;
    }
}
