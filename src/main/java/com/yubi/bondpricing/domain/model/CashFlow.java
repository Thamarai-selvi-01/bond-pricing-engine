
package com.yubi.bondpricing.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public record CashFlow(
        LocalDate paymentDate,
        BigDecimal couponAmount,
        BigDecimal principalAmount
) {

    public CashFlow {
        Objects.requireNonNull(paymentDate, "Payment date cannot be null");
        Objects.requireNonNull(couponAmount, "Coupon cannot be null");
        Objects.requireNonNull(principalAmount, "Principal cannot be null");

        if (couponAmount.signum() < 0 || principalAmount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Cash flow amounts cannot be negative");
        }
    }

    public BigDecimal totalAmount() {
        return couponAmount.add(principalAmount);
    }
}
