
package com.yubi.bondpricing.api.dto;

import com.yubi.bondpricing.domain.CouponFrequency;
import com.yubi.bondpricing.domain.DayCountConvention;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record YieldToMaturityRequest(

        @NotBlank(message = "Bond ID is required")
        String bondId,

        @NotNull(message = "Face value is required")
        @DecimalMin(value = "0.0", inclusive = false,
                message = "Face value must be positive")
        BigDecimal faceValue,

        @NotNull(message = "Coupon rate is required")
        @DecimalMin(value = "0.0",
                message = "Coupon rate cannot be negative")
        BigDecimal couponRate,

        @NotNull(message = "Issue date is required")
        LocalDate issueDate,

        @NotNull(message = "Maturity date is required")
        LocalDate maturityDate,

        @NotNull(message = "Coupon frequency is required")
        CouponFrequency frequency,

        @NotNull(message = "Day count convention is required")
        DayCountConvention dayCountConvention,

        @NotNull(message = "Valuation date is required")
        LocalDate valuationDate,

        @NotNull(message = "Market price is required")
        @DecimalMin(value = "0.0", inclusive = false,
                message = "Market price must be positive")
        BigDecimal marketPrice
) {
}
