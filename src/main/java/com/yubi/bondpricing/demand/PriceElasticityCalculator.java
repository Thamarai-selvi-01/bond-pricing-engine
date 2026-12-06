
package com.yubi.bondpricing.demand;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class PriceElasticityCalculator {

    private static final int RESULT_SCALE = 8;

    public DemandEstimate estimateDemand(
            BigDecimal referencePrice,
            BigDecimal referenceQuantity,
            BigDecimal evaluatedPrice,
            BigDecimal elasticity
    ) {
        Objects.requireNonNull(referencePrice);
        Objects.requireNonNull(referenceQuantity);
        Objects.requireNonNull(evaluatedPrice);
        Objects.requireNonNull(elasticity);

        if (referencePrice.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Reference price must be positive");
        }

        if (referenceQuantity.signum() < 0) {
            throw new IllegalArgumentException(
                    "Reference quantity cannot be negative");
        }

        if (evaluatedPrice.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Evaluated price must be positive");
        }

        if (elasticity.signum() > 0) {
            throw new IllegalArgumentException(
                    "Demand elasticity must be zero or negative");
        }

        double priceRatio = evaluatedPrice
                .divide(referencePrice, 16, RoundingMode.HALF_EVEN)
                .doubleValue();

        double elasticityValue = elasticity.doubleValue();

        double estimatedQuantity = referenceQuantity.doubleValue()
                * Math.pow(priceRatio, elasticityValue);

        if (!Double.isFinite(estimatedQuantity)
                || estimatedQuantity < 0.0) {
            throw new ArithmeticException(
                    "Invalid estimated demand");
        }

        return new DemandEstimate(
                BigDecimal.valueOf(estimatedQuantity)
                        .setScale(RESULT_SCALE, RoundingMode.HALF_EVEN),
                elasticity,
                referencePrice,
                evaluatedPrice
        );
    }
}

