
package com.yubi.bondpricing.marketdata;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface MarketDataProvider {

    BigDecimal getAnnualYield(
            LocalDate valuationDate,
            LocalDate maturityDate
    );
}
