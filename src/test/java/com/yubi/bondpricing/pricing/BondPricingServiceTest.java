
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.convention.DayCountCalculator;
import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.domain.CouponFrequency;
import com.yubi.bondpricing.domain.DayCountConvention;
import com.yubi.bondpricing.schedule.CashFlowGenerator;
import com.yubi.bondpricing.risk.BondRiskCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BondPricingServiceTest {

    private final BondPricingService pricingService =
        new BondPricingService(
                new CashFlowGenerator(),
                new PresentValueCalculator(),
                new AccruedInterestCalculator(
                        new DayCountCalculator()
                ),
                new BondRiskCalculator()
        );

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
    void shouldCalculateDirtyAndCleanPrice() {

        BondPricingResult result = pricingService.price(
                createBond(),
                LocalDate.of(2025, 10, 1),
                new BigDecimal("0.08")
        );

        assertTrue(result.dirtyPrice().signum() > 0);
        assertTrue(result.accruedInterest().signum() > 0);
        assertTrue(result.cleanPrice().signum() > 0);

        assertEquals(
                0,
                result.dirtyPrice()
                        .subtract(result.accruedInterest())
                        .compareTo(result.cleanPrice())
        );
    }

    @Test
    void dirtyPriceShouldExceedCleanPriceWhenAccruedInterestIsPositive() {

        BondPricingResult result = pricingService.price(
                createBond(),
                LocalDate.of(2025, 10, 1),
                new BigDecimal("0.08")
        );

        assertTrue(
                result.dirtyPrice().compareTo(result.cleanPrice()) > 0
        );
    }

    @Test
    void shouldRejectValuationDateBeforeIssueDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> pricingService.price(
                        createBond(),
                        LocalDate.of(2024, 12, 31),
                        new BigDecimal("0.08")
                )
        );
    }

    @Test
    void shouldRejectValuationDateAfterMaturityDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> pricingService.price(
                        createBond(),
                        LocalDate.of(2027, 1, 2),
                        new BigDecimal("0.08")
                )
        );
    }
}
