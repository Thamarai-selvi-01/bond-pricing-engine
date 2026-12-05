package com.yubi.bondpricing.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public record Bond(

        String bondId,

        BigDecimal faceValue,

        BigDecimal couponRate,

        LocalDate issueDate,

        LocalDate maturityDate,

        CouponFrequency frequency,

        DayCountConvention dayCountConvention

) {

    public Bond {
        Objects.requireNonNull(bondId, "Bond ID cannot be null");
        Objects.requireNonNull(faceValue, "Face value cannot be null");
        Objects.requireNonNull(couponRate, "Coupon rate cannot be null");
        Objects.requireNonNull(issueDate, "Issue date cannot be null");
        Objects.requireNonNull(maturityDate, "Maturity date cannot be null");
        Objects.requireNonNull(frequency, "Frequency cannot be null");
        Objects.requireNonNull(dayCountConvention,
                "Day count convention cannot be null");

        if (bondId.isBlank()) {
            throw new IllegalArgumentException("Bond ID cannot be blank");
        }

        if (faceValue.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Face value must be positive");
        }

        if (couponRate.signum() < 0) {
            throw new IllegalArgumentException(
                    "Coupon rate cannot be negative");
        }

        if (!maturityDate.isAfter(issueDate)) {
            throw new IllegalArgumentException(
                    "Maturity date must be after issue date");
        }
    }
}
