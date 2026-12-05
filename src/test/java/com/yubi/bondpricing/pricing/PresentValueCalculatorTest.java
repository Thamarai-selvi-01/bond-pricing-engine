
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.domain.model.CashFlow;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PresentValueCalculatorTest {

    private final PresentValueCalculator calculator =
            new PresentValueCalculator();

    @Test
    void shouldCalculatePresentValueOfFutureCashFlows() {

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

        BigDecimal result = calculator.calculate(
                cashFlows,
                LocalDate.of(2026, 1, 1),
                new BigDecimal("0.08"),
                2
        );

        assertTrue(result.compareTo(BigDecimal.ZERO) > 0);
        assertTrue(result.compareTo(new BigDecimal("1100")) < 0);
    }

    @Test
    void shouldRejectInvalidYield() {

        List<CashFlow> cashFlows = List.of(
                new CashFlow(
                        LocalDate.of(2027, 1, 1),
                        new BigDecimal("40.00"),
                        new BigDecimal("1000.00")
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        cashFlows,
                        LocalDate.of(2026, 1, 1),
                        new BigDecimal("-1.0"),
                        2
                )
        );
    }
}
