
package com.yubi.bondpricing.schedule;

import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.domain.CouponFrequency;
import com.yubi.bondpricing.domain.DayCountConvention;
import com.yubi.bondpricing.domain.model.CashFlow;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CashFlowGeneratorTest {

    private final CashFlowGenerator generator =
            new CashFlowGenerator();

    @Test
    void shouldGenerateCorrectSemiannualCashFlows() {

        Bond bond = new Bond(
                "BOND-001",
                new BigDecimal("1000.00"),
                new BigDecimal("0.08"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2027, 1, 1),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACTUAL_365_FIXED
        );

        List<CashFlow> cashFlows = generator.generate(bond);

        assertEquals(4, cashFlows.size());

        assertEquals(
                LocalDate.of(2025, 7, 1),
                cashFlows.get(0).paymentDate()
        );

        assertEquals(
                0,
                cashFlows.get(0).couponAmount()
                        .compareTo(new BigDecimal("40.00"))
        );

        CashFlow finalPayment = cashFlows.get(3);

        assertEquals(
                0,
                finalPayment.totalAmount()
                        .compareTo(new BigDecimal("1040.00"))
        );

        assertEquals(
                0,
                finalPayment.principalAmount()
                        .compareTo(new BigDecimal("1000.00"))
        );
    }

    @Test
    void shouldRejectIrregularFirstCouponPeriod() {

        Bond bond = new Bond(
                "BOND-002",
                new BigDecimal("1000.00"),
                new BigDecimal("0.08"),
                LocalDate.of(2025, 2, 1),
                LocalDate.of(2027, 1, 1),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACTUAL_365_FIXED
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> generator.generate(bond)
        );
    }
}
