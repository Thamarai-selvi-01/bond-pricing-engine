
package com.yubi.bondpricing.api.dto;

import com.yubi.bondpricing.pricing.BondPricingResult;
import com.yubi.bondpricing.risk.BondRiskMetrics;

import java.math.BigDecimal;

public record BondPricingResponse(
        BigDecimal dirtyPrice,
        BigDecimal accruedInterest,
        BigDecimal cleanPrice,
        BigDecimal macaulayDuration,
        BigDecimal modifiedDuration,
        BigDecimal convexity
) {

    public static BondPricingResponse from(BondPricingResult result) {

        BondRiskMetrics risk = result.riskMetrics();

        return new BondPricingResponse(
                result.dirtyPrice(),
                result.accruedInterest(),
                result.cleanPrice(),
                risk.macaulayDuration(),
                risk.modifiedDuration(),
                risk.convexity()
        );
    }
}
