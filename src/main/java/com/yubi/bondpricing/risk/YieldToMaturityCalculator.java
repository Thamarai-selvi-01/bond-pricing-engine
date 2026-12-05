
package com.yubi.bondpricing.risk;

import com.yubi.bondpricing.domain.model.CashFlow;
import com.yubi.bondpricing.pricing.PresentValueCalculator;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class YieldToMaturityCalculator {

    private static final MathContext MATH_CONTEXT =
            new MathContext(16, RoundingMode.HALF_EVEN);

    private static final int MAX_ITERATIONS = 200;
    private static final double TOLERANCE = 1.0e-7;

    private final PresentValueCalculator presentValueCalculator;

    public YieldToMaturityCalculator(
            PresentValueCalculator presentValueCalculator
    ) {
        this.presentValueCalculator = Objects.requireNonNull(
                presentValueCalculator,
                "Present value calculator cannot be null"
        );
    }

    public BigDecimal calculate(
            List<CashFlow> cashFlows,
            LocalDate valuationDate,
            BigDecimal marketPrice,
            int paymentsPerYear
    ) {
        Objects.requireNonNull(cashFlows, "Cash flows cannot be null");
        Objects.requireNonNull(valuationDate, "Valuation date cannot be null");
        Objects.requireNonNull(marketPrice, "Market price cannot be null");

        if (cashFlows.isEmpty()) {
            throw new IllegalArgumentException("Cash flows cannot be empty");
        }

        if (marketPrice.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Market price must be positive");
        }

        if (paymentsPerYear <= 0) {
            throw new IllegalArgumentException(
                    "Payments per year must be positive");
        }

        double targetPrice = marketPrice.doubleValue();

        if (!Double.isFinite(targetPrice)) {
            throw new IllegalArgumentException("Invalid market price");
        }

        double low = -0.99;
        double high = 1.0;

        double lowPrice = priceAtYield(
        cashFlows, valuationDate, low, paymentsPerYear);

        double highPrice = priceAtYield(
        cashFlows, valuationDate, high, paymentsPerYear);

        // Expand upper bound until the market price is bracketed.
        int expansionCount = 0;

        while (highPrice > targetPrice && expansionCount < 100) {
            high = high * 2.0 + 1.0;

            highPrice = priceAtYield(
                    cashFlows, valuationDate, high, paymentsPerYear);

            expansionCount++;
        }

        if (lowPrice < targetPrice || highPrice > targetPrice) {
            throw new IllegalArgumentException(
                    "Unable to bracket a valid yield for this market price");
        }

        // Bisection: reliable convergence for conventional positive cash flows.
        for (int i = 0; i < MAX_ITERATIONS; i++) {

            double mid = (low + high) / 2.0;

            double calculatedPrice = priceAtYield(
                    cashFlows, valuationDate, mid, paymentsPerYear);

            if (Math.abs(calculatedPrice - targetPrice) <= TOLERANCE) {
                return BigDecimal.valueOf(mid)
                        .round(MATH_CONTEXT);
            }

            if (calculatedPrice > targetPrice) {
                low = mid;
            } else {
                high = mid;
            }
        }

        throw new ArithmeticException(
                "YTM calculation did not converge");
    }

    private double priceAtYield(
            List<CashFlow> cashFlows,
            LocalDate valuationDate,
            double annualYield,
            int paymentsPerYear
    ) {
        return presentValueCalculator.calculate(
                cashFlows,
                valuationDate,
                BigDecimal.valueOf(annualYield),
                paymentsPerYear
        ).doubleValue();
    }
}
