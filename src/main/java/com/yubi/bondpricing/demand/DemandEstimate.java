
package com.yubi.bondpricing.demand;

import java.math.BigDecimal;
import java.util.Objects;

public record DemandEstimate(
        BigDecimal estimatedQuantity,
        BigDecimal priceElasticity,
        BigDecimal referencePrice,
        BigDecimal evaluatedPrice
) {
    public DemandEstimate {
        Objects.requireNonNull(estimatedQuantity);
        Objects.requireNonNull(priceElasticity);
        Objects.requireNonNull(referencePrice);
        Objects.requireNonNull(evaluatedPrice);

        if (estimatedQuantity.signum() < 0) {
            throw new IllegalArgumentException(
                    "Estimated quantity cannot be negative");
        }
    }
}
