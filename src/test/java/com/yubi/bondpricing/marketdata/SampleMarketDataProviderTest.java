
package com.yubi.bondpricing.marketdata;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SampleMarketDataProviderTest {

    private final MarketDataProvider provider =
            new SampleMarketDataProvider();

    @Test
    void shouldReturnOneYearYield() {
        BigDecimal yield = provider.getAnnualYield(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 1, 1));

        assertEquals(
                0,
                yield.compareTo(new BigDecimal("0.0650")));
    }

    @Test
    void shouldInterpolateFourYearYield() {
        BigDecimal yield = provider.getAnnualYield(
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2030, 1, 1));

        assertTrue(
                yield.compareTo(new BigDecimal("0.0700")) > 0);

        assertTrue(
                yield.compareTo(new BigDecimal("0.0725")) < 0);
    }

    @Test
    void shouldRejectInvalidMaturity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> provider.getAnnualYield(
                        LocalDate.of(2026, 1, 1),
                        LocalDate.of(2025, 1, 1)));
    }
}
