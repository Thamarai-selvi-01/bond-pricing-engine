
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.risk.BondRiskMetrics;

import java.math.BigDecimal;
import java.util.Objects;

public record BondPricingResult(
        BigDecimal dirtyPrice,
        BigDecimal accruedInterest,
        BigDecimal cleanPrice,
        BondRiskMetrics riskMetrics
) {
    public BondPricingResult {
        Objects.requireNonNull(dirtyPrice, "Dirty price cannot be null");
        Objects.requireNonNull(accruedInterest, "Accrued interest cannot be null");
        Objects.requireNonNull(cleanPrice, "Clean price cannot be null");
        Objects.requireNonNull(riskMetrics, "Risk metrics cannot be null");
    }
}
