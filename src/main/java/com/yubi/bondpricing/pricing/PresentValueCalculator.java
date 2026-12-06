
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

    private static final MathContext MC =
            new MathContext(34, RoundingMode.HALF_EVEN);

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
                BigDecimal.valueOf(paymentsPerYear), MC);

        BigDecimal periodicRateBase =
                BigDecimal.ONE.add(periodicYield, MC);

        BigDecimal totalPresentValue = BigDecimal.ZERO;

        for (CashFlow cashFlow : cashFlows) {

            if (!cashFlow.paymentDate().isAfter(valuationDate)) {
                continue;
            }

            long days = ChronoUnit.DAYS.between(
                    valuationDate,
                    cashFlow.paymentDate());

            BigDecimal periods = BigDecimal.valueOf(days)
                    .multiply(BigDecimal.valueOf(paymentsPerYear), MC)
                    .divide(BigDecimal.valueOf(365), MC);

            BigDecimal discountFactor =
                    periodicRateBase.pow(1, MC);

            // Calculate fractional-period discounting using
            // exp(periods * ln(periodicRateBase)).
            BigDecimal exponent = periods.multiply(
                    BigDecimal.valueOf(
                            Math.log(periodicRateBase.doubleValue())),
                    MC);

            double exponentValue = Math.exp(exponent.doubleValue());

            if (!Double.isFinite(exponentValue)
                    || exponentValue <= 0.0) {
                throw new ArithmeticException(
                        "Invalid discount factor");
            }

            discountFactor = BigDecimal.valueOf(exponentValue);

            BigDecimal presentValue = cashFlow.totalAmount()
                    .divide(discountFactor, MC);

            totalPresentValue =
                    totalPresentValue.add(presentValue, MC);
        }

        return totalPresentValue.setScale(
                RESULT_SCALE, RoundingMode.HALF_EVEN);
    }
}
