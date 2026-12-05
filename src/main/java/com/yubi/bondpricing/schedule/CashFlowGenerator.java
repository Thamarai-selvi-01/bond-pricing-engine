
package com.yubi.bondpricing.schedule;

import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.domain.model.CashFlow;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class CashFlowGenerator {

    private static final int MONEY_SCALE = 2;

    public List<CashFlow> generate(Bond bond) {

        Objects.requireNonNull(bond, "Bond cannot be null");

        int paymentsPerYear =
                bond.frequency().getPaymentsPerYear();

        int monthsPerPeriod = 12 / paymentsPerYear;

        List<LocalDate> paymentDates = new ArrayList<>();

        // Generate coupon dates backwards from maturity.
        boolean issueDateAligned = false;

        for (int period = 0; ; period++) {

            LocalDate paymentDate = bond.maturityDate()
                    .minusMonths((long) monthsPerPeriod * period);

            if (paymentDate.equals(bond.issueDate())) {
                issueDateAligned = true;
                break;
            }

            if (paymentDate.isBefore(bond.issueDate())) {
                break;
            }

            paymentDates.add(paymentDate);
        }

        if (!issueDateAligned) {
            throw new IllegalArgumentException(
                    "Irregular first coupon periods are not yet supported");
        }

        if (paymentDates.isEmpty()) {
            throw new IllegalArgumentException(
                    "Bond has no future coupon payment dates");
        }

        // Dates were generated backwards; reverse to chronological order.
        Collections.reverse(paymentDates);

        BigDecimal couponAmount = bond.faceValue()
                .multiply(bond.couponRate())
                .divide(
                        BigDecimal.valueOf(paymentsPerYear),
                        MONEY_SCALE,
                        RoundingMode.HALF_EVEN
                );

        List<CashFlow> cashFlows = new ArrayList<>();

        for (LocalDate paymentDate : paymentDates) {

            boolean isMaturity =
                    paymentDate.equals(bond.maturityDate());

            BigDecimal principalAmount = isMaturity
                    ? bond.faceValue()
                    : BigDecimal.ZERO.setScale(MONEY_SCALE);

            cashFlows.add(new CashFlow(
                    paymentDate,
                    couponAmount,
                    principalAmount
            ));
        }

        return List.copyOf(cashFlows);
    }
}
