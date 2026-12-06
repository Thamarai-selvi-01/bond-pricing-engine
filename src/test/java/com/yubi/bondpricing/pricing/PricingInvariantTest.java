
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.domain.model.CashFlow;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PricingInvariantTest {

    private final PresentValueCalculator calculator =
            new PresentValueCalculator();

    private final LocalDate valuationDate =
            LocalDate.of(2026, 1, 1);

    private final List<CashFlow> cashFlows = List.of(
            new CashFlow(
                    LocalDate.of(2027, 1, 1),
                    new BigDecimal("50"),
                    BigDecimal.ZERO),
            new CashFlow(
                    LocalDate.of(2028, 1, 1),
                    new BigDecimal("50"),
                    new BigDecimal("1000"))
    );

    @Test
    void zeroYieldShouldEqualSumOfFutureCashFlows() {

        BigDecimal price = calculator.calculate(
                cashFlows,
                valuationDate,
                BigDecimal.ZERO,
                2);

        assertEquals(
                0,
                price.compareTo(new BigDecimal("1100")));
    }

    @Test
    void higherYieldShouldProduceLowerBondPrice() {

        BigDecimal lowYieldPrice = calculator.calculate(
                cashFlows,
                valuationDate,
                new BigDecimal("0.05"),
                2);

        BigDecimal highYieldPrice = calculator.calculate(
                cashFlows,
                valuationDate,
                new BigDecimal("0.10"),
                2);

        assertTrue(lowYieldPrice.compareTo(highYieldPrice) > 0);
    }

    @Test
    void negativeYieldAboveMinusOneShouldBeAccepted() {

        BigDecimal price = calculator.calculate(
                cashFlows,
                valuationDate,
                new BigDecimal("-0.01"),
                2);

        assertTrue(price.signum() > 0);
    }

    @Test
    void pastCashFlowsShouldNotAffectPresentValue() {

        List<CashFlow> flowsWithPastPayment = List.of(
                new CashFlow(
                        LocalDate.of(2025, 1, 1),
                        new BigDecimal("500"),
                        BigDecimal.ZERO),
                cashFlows.get(0),
                cashFlows.get(1)
        );

        BigDecimal originalPrice = calculator.calculate(
                cashFlows,
                valuationDate,
                new BigDecimal("0.075"),
                2);

        BigDecimal modifiedPrice = calculator.calculate(
                flowsWithPastPayment,
                valuationDate,
                new BigDecimal("0.075"),
                2);

        assertEquals(
                0,
                originalPrice.compareTo(modifiedPrice));
    }
}
