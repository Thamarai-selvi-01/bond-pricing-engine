
package com.yubi.bondpricing.risk;

import java.math.BigDecimal;
import java.util.Objects;

public record BondRiskMetrics(
        BigDecimal macaulayDuration,
        BigDecimal modifiedDuration,
        BigDecimal convexity
) {
    public BondRiskMetrics {
        Objects.requireNonNull(macaulayDuration,
                "Macaulay duration cannot be null");
        Objects.requireNonNull(modifiedDuration,
                "Modified duration cannot be null");
        Objects.requireNonNull(convexity,
                "Convexity cannot be null");

        if (macaulayDuration.signum() < 0
                || modifiedDuration.signum() < 0
                || convexity.signum() < 0) {
            throw new IllegalArgumentException(
                    "Risk metrics cannot be negative");
        }
    }
}
