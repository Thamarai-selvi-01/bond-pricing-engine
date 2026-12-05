
package com.yubi.bondpricing.convention;

import com.yubi.bondpricing.domain.DayCountConvention;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DayCountCalculatorTest {

    private final DayCountCalculator calculator =
            new DayCountCalculator();

    @Test
    void shouldCalculateActual365Fixed() {

        double result = calculator.yearFraction(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2026, 1, 1),
                DayCountConvention.ACTUAL_365_FIXED
        );

        assertEquals(1.0, result, 0.000001);
    }

    @Test
    void shouldCalculateActual360() {

        double result = calculator.yearFraction(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2026, 1, 1),
                DayCountConvention.ACTUAL_360
        );

        assertEquals(365.0 / 360.0, result, 0.000001);
    }

    @Test
    void shouldCalculateThirty360Us() {

        double result = calculator.yearFraction(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2026, 1, 1),
                DayCountConvention.THIRTY_360_US
        );

        assertEquals(1.0, result, 0.000001);
    }

    @Test
    void shouldCalculateActualActualIsdaAcrossLeapYear() {

        double result = calculator.yearFraction(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2025, 1, 1),
                DayCountConvention.ACTUAL_ACTUAL_ISDA
        );

        assertEquals(1.0, result, 0.000001);
    }

    @Test
    void shouldRejectEndDateBeforeStartDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.yearFraction(
                        LocalDate.of(2025, 2, 1),
                        LocalDate.of(2025, 1, 1),
                        DayCountConvention.ACTUAL_365_FIXED
                )
        );
    }
}
