
package com.yubi.bondpricing.demand;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PriceElasticityCalculatorTest {

    private final PriceElasticityCalculator calculator =
            new PriceElasticityCalculator();

    @Test
    void shouldReturnReferenceQuantityAtReferencePrice() {
        DemandEstimate result = calculator.estimateDemand(
                new BigDecimal("1000"),
                new BigDecimal("500"),
                new BigDecimal("1000"),
                new BigDecimal("-2"));

        assertEquals(
                0,
                result.estimatedQuantity()
                        .compareTo(new BigDecimal("500")));
    }

    @Test
    void shouldReduceDemandWhenPriceIncreases() {
        DemandEstimate result = calculator.estimateDemand(
                new BigDecimal("1000"),
                new BigDecimal("500"),
                new BigDecimal("1100"),
                new BigDecimal("-2"));

        assertTrue(
                result.estimatedQuantity()
                        .compareTo(new BigDecimal("500")) < 0);
    }

    @Test
    void shouldIncreaseDemandWhenPriceDecreases() {
        DemandEstimate result = calculator.estimateDemand(
                new BigDecimal("1000"),
                new BigDecimal("500"),
                new BigDecimal("900"),
                new BigDecimal("-2"));

        assertTrue(
                result.estimatedQuantity()
                        .compareTo(new BigDecimal("500")) > 0);
    }

    @Test
    void shouldRejectNegativeReferencePrice() {
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.estimateDemand(
                        new BigDecimal("-1000"),
                        new BigDecimal("500"),
                        new BigDecimal("1000"),
                        new BigDecimal("-2")));
    }

    @Test
    void shouldRejectPositiveElasticity() {
        assertThrows(
                IllegalArgumentException.class,
                () -> calculator.estimateDemand(
                        new BigDecimal("1000"),
                        new BigDecimal("500"),
                        new BigDecimal("1100"),
                        new BigDecimal("2")));
    }
}
