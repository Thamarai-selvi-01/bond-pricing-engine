
package com.yubi.bondpricing.risk;

import com.yubi.bondpricing.domain.model.CashFlow;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BondRiskCalculatorTest {

    private final BondRiskCalculator calculator =
            new BondRiskCalculator();

    private final List<CashFlow> cashFlows = List.of(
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

    private final LocalDate valuationDate =
            LocalDate.of(2026, 1, 1);

    @Test
    void shouldCalculateAllRiskMetrics() {

        BondRiskMetrics metrics = calculator.calculate(
                cashFlows,
                valuationDate,
                new BigDecimal("0.08"),
                2
        );

        assertNotNull(metrics);
        assertTrue(metrics.macaulayDuration().signum() > 0);
        assertTrue(metrics.modifiedDuration().signum() > 0);
        assertTrue(metrics.convexity().signum() > 0);
    }

    @Test
    void modifiedDurationShouldBeLessThanMacaulayDurationForPositiveYield() {

        BondRiskMetrics metrics = calculator.calculate(
                cashFlows,
                valuationDate,
                new BigDecimal("0.08"),
                2
        );

        assertTrue(
                metrics.modifiedDuration()
                        .compareTo(metrics.macaulayDuration()) < 0
        );
    }

    @Test
    void shouldRejectEmptyCashFlows() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        List.of(),
                        valuationDate,
                        new BigDecimal("0.08"),
                        2
                )
        );
    }

    @Test
    void shouldRejectInvalidYield() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        cashFlows,
                        valuationDate,
                        new BigDecimal("-1.00"),
                        2
                )
        );
    }

    @Test
    void shouldRejectInvalidPaymentFrequency() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        cashFlows,
                        valuationDate,
                        new BigDecimal("0.08"),
                        0
                )
        );
    }
}
