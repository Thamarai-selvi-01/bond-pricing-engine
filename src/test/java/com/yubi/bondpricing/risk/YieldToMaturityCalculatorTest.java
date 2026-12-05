
package com.yubi.bondpricing.risk;

import com.yubi.bondpricing.domain.model.CashFlow;
import com.yubi.bondpricing.pricing.PresentValueCalculator;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class YieldToMaturityCalculatorTest {

    private final PresentValueCalculator pvCalculator =
            new PresentValueCalculator();

    private final YieldToMaturityCalculator calculator =
            new YieldToMaturityCalculator(pvCalculator);

    @Test
    void shouldCalculateYieldFromKnownMarketPrice() {

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2026, 7, 1),
                        new BigDecimal("40.00"),
                        BigDecimal.ZERO
                ),
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("40.00"),
                        new BigDecimal("1000.00")
                )
        );

        LocalDate valuationDate = LocalDate.of(2026, 1, 1);

        BigDecimal marketPrice = pvCalculator.calculate(
                cashFlows,
                valuationDate,
                new BigDecimal("0.08"),
                2
        );

        BigDecimal yield = calculator.calculate(
                cashFlows,
                valuationDate,
                marketPrice,
                2
        );

        assertEquals(
        0.08,
        yield.doubleValue(),
        1.0e-7
);
    }

    @Test
    void shouldRejectNonPositiveMarketPrice() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        List.of(
                                new CashFlow(
                                        LocalDate.of(2027, 1, 1),
                                        new BigDecimal("40.00"),
                                        new BigDecimal("1000.00")
                                )
                        ),
                        LocalDate.of(2026, 1, 1),
                        BigDecimal.ZERO,
                        2
                )
        );
    }
}
