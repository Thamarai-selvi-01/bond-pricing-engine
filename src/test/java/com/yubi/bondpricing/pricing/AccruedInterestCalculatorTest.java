
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.convention.DayCountCalculator;
import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.domain.CouponFrequency;
import com.yubi.bondpricing.domain.DayCountConvention;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AccruedInterestCalculatorTest {

    private final AccruedInterestCalculator calculator =
            new AccruedInterestCalculator(new DayCountCalculator());

    private Bond createBond() {
        return new Bond(
                "BOND-001",
                new BigDecimal("1000.00"),
                new BigDecimal("0.08"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2027, 1, 1),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACTUAL_365_FIXED
        );
    }

    @Test
    void shouldReturnZeroOnCouponDate() {

        BigDecimal result = calculator.calculate(
                createBond(),
                LocalDate.of(2025, 7, 1)
        );

        assertEquals(
                0,
                result.compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    void shouldCalculateAccruedInterestBetweenCouponDates() {

        BigDecimal result = calculator.calculate(
                createBond(),
                LocalDate.of(2025, 10, 1)
        );

        // July 1 to October 1 = 92 days.
        // Annual coupon = 80.
        // Coupon period = 184 days.
        // Accrued interest = 80 * 92 / 184 = 40.
        assertEquals(
                0,
                result.compareTo(new BigDecimal("40.00000000"))
        );
    }

    @Test
    void shouldReturnZeroOnIssueDate() {

        BigDecimal result = calculator.calculate(
                createBond(),
                LocalDate.of(2025, 1, 1)
        );

        assertEquals(
                0,
                result.compareTo(BigDecimal.ZERO)
        );
    }

    @Test
    void shouldRejectSettlementBeforeIssueDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        createBond(),
                        LocalDate.of(2024, 12, 31)
                )
        );
    }

    @Test
    void shouldRejectSettlementAfterMaturityDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.calculate(
                        createBond(),
                        LocalDate.of(2027, 1, 2)
                )
        );
    }
}
