
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.domain.model.CashFlow;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

public class PresentValueCalculator {

    private static final MathContext MATH_CONTEXT =
            new MathContext(16, RoundingMode.HALF_EVEN);

    private static final int RESULT_SCALE = 8;

    public BigDecimal calculate(
            List<CashFlow> cashFlows,
            LocalDate valuationDate,
            BigDecimal annualYield,
            int paymentsPerYear
    ) {
        Objects.requireNonNull(cashFlows, "Cash flows cannot be null");
        Objects.requireNonNull(valuationDate, "Valuation date cannot be null");
        Objects.requireNonNull(annualYield, "Yield cannot be null");

        if (cashFlows.isEmpty()) {
            throw new IllegalArgumentException("Cash flows cannot be empty");
        }

        if (annualYield.compareTo(BigDecimal.ONE.negate()) <= 0) {
    throw new IllegalArgumentException(
            "Yield must be greater than -100%");
}

        if (paymentsPerYear <= 0) {
            throw new IllegalArgumentException(
                    "Payments per year must be positive");
        }

        BigDecimal periodicYield = annualYield.divide(
                BigDecimal.valueOf(paymentsPerYear),
                MATH_CONTEXT
        );

        BigDecimal periodicRateBase =
                BigDecimal.ONE.add(periodicYield, MATH_CONTEXT);

        double totalPresentValue = 0.0;

        for (CashFlow cashFlow : cashFlows) {

            if (!cashFlow.paymentDate().isAfter(valuationDate)) {
                continue;
            }

            long days = ChronoUnit.DAYS.between(
                    valuationDate,
                    cashFlow.paymentDate()
            );

            double periods = (double) days / 365.0
                    * paymentsPerYear;

            double discountFactor = Math.pow(
                    periodicRateBase.doubleValue(),
                    periods
            );

            if (!Double.isFinite(discountFactor) || discountFactor <= 0.0) {
                throw new ArithmeticException(
                        "Invalid discount factor");
            }

            double presentValue = cashFlow.totalAmount().doubleValue()
                    / discountFactor;

            if (!Double.isFinite(presentValue)) {
                throw new ArithmeticException(
                        "Invalid present value");
            }

            totalPresentValue += presentValue;
        }

        if (!Double.isFinite(totalPresentValue)) {
            throw new ArithmeticException(
                    "Total present value is not finite");
        }

        return BigDecimal.valueOf(totalPresentValue)
                .setScale(RESULT_SCALE, RoundingMode.HALF_EVEN);
    }
}
