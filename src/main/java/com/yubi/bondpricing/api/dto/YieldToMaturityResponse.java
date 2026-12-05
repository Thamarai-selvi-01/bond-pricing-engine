
package com.yubi.bondpricing.api.dto;

import java.math.BigDecimal;

public record YieldToMaturityResponse(
        String bondId,
        BigDecimal marketPrice,
        BigDecimal yieldToMaturity
) {
}
