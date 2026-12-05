
package com.yubi.bondpricing.risk;

import com.yubi.bondpricing.domain.model.CashFlow;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

public class BondRiskCalculator {

    private static final int RESULT_SCALE = 8;

    public BondRiskMetrics calculate(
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

        double periodicYield =
                annualYield.doubleValue() / paymentsPerYear;

        double periodicRateBase = 1.0 + periodicYield;

        double totalPresentValue = 0.0;
        double weightedTime = 0.0;
        double convexityNumerator = 0.0;

        for (CashFlow cashFlow : cashFlows) {

            if (!cashFlow.paymentDate().isAfter(valuationDate)) {
                continue;
            }

            long days = ChronoUnit.DAYS.between(
                    valuationDate,
                    cashFlow.paymentDate()
            );

            double timeInYears = days / 365.0;
            double periods = timeInYears * paymentsPerYear;

            double discountFactor = Math.pow(
                    periodicRateBase,
                    periods
            );

            if (!Double.isFinite(discountFactor)
                    || discountFactor <= 0.0) {
                throw new ArithmeticException(
                        "Invalid discount factor");
            }

            double presentValue =
                    cashFlow.totalAmount().doubleValue()
                            / discountFactor;

            totalPresentValue += presentValue;
            weightedTime += timeInYears * presentValue;

            convexityNumerator +=
                    presentValue
                            * periods
                            * (periods + 1.0)
                            / (periodicRateBase * periodicRateBase
                            * paymentsPerYear * paymentsPerYear);
        }

        if (!Double.isFinite(totalPresentValue)
                || totalPresentValue <= 0.0) {
            throw new IllegalArgumentException(
                    "Total present value must be positive");
        }

        double macaulayDuration =
                weightedTime / totalPresentValue;

        double modifiedDuration =
                macaulayDuration / periodicRateBase;

        double convexity =
                convexityNumerator / totalPresentValue;

        return new BondRiskMetrics(
                BigDecimal.valueOf(macaulayDuration)
                        .setScale(RESULT_SCALE, RoundingMode.HALF_EVEN),
                BigDecimal.valueOf(modifiedDuration)
                        .setScale(RESULT_SCALE, RoundingMode.HALF_EVEN),
                BigDecimal.valueOf(convexity)
                        .setScale(RESULT_SCALE, RoundingMode.HALF_EVEN)
        );
    }
}
