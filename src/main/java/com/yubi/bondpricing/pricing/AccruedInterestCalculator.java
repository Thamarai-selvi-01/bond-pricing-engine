
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.convention.DayCountCalculator;
import com.yubi.bondpricing.domain.DayCountConvention;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

public class AccruedInterestCalculator {

    private static final MathContext MATH_CONTEXT =
            new MathContext(16, RoundingMode.HALF_EVEN);

    private static final int MONEY_SCALE = 8;

    private final DayCountCalculator dayCountCalculator;

    public AccruedInterestCalculator(
            DayCountCalculator dayCountCalculator
    ) {
        this.dayCountCalculator = Objects.requireNonNull(
                dayCountCalculator,
                "Day count calculator cannot be null"
        );
    }

    public BigDecimal calculate(
            Bond bond,
            LocalDate settlementDate
    ) {
        Objects.requireNonNull(bond, "Bond cannot be null");
        Objects.requireNonNull(settlementDate, "Settlement date cannot be null");

        if (settlementDate.isBefore(bond.issueDate())
                || settlementDate.isAfter(bond.maturityDate())) {
            throw new IllegalArgumentException(
                    "Settlement date must be within bond lifetime");
        }

        int monthsPerPeriod =
                12 / bond.frequency().getPaymentsPerYear();

        LocalDate nextCouponDate = bond.maturityDate();

        while (nextCouponDate.isAfter(settlementDate)) {
            LocalDate previousCouponDate = nextCouponDate
                    .minusMonths(monthsPerPeriod);

            if (!previousCouponDate.isAfter(settlementDate)) {

                if (settlementDate.equals(previousCouponDate)) {
                    return BigDecimal.ZERO.setScale(MONEY_SCALE);
                }

                double accruedYearFraction =
                        dayCountCalculator.yearFraction(
                                previousCouponDate,
                                settlementDate,
                                bond.dayCountConvention()
                        );

                double couponPeriodYearFraction =
                        dayCountCalculator.yearFraction(
                                previousCouponDate,
                                nextCouponDate,
                                bond.dayCountConvention()
                        );

                if (couponPeriodYearFraction <= 0.0) {
                    throw new IllegalArgumentException(
                            "Invalid coupon period");
                }

                BigDecimal annualCoupon = bond.faceValue()
                        .multiply(bond.couponRate(), MATH_CONTEXT);

                BigDecimal accruedInterest = annualCoupon
                        .multiply(
                                BigDecimal.valueOf(accruedYearFraction),
                                MATH_CONTEXT
                        )
                        .divide(
                                BigDecimal.valueOf(couponPeriodYearFraction),
                                MATH_CONTEXT
                        );

                return accruedInterest.setScale(
                        MONEY_SCALE,
                        RoundingMode.HALF_EVEN
                );
            }

            nextCouponDate = previousCouponDate;
        }

        return BigDecimal.ZERO.setScale(MONEY_SCALE);
    }
}
