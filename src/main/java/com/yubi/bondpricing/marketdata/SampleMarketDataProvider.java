
package com.yubi.bondpricing.marketdata;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.TreeMap;

public class SampleMarketDataProvider implements MarketDataProvider {

    private static final MathContext MC =
            new MathContext(20, RoundingMode.HALF_EVEN);

    private final NavigableMap<Integer, BigDecimal> yieldCurve;

    public SampleMarketDataProvider() {
        this.yieldCurve = new TreeMap<>();

        // Illustrative sample annual yields, not live market quotes.
        yieldCurve.put(1, new BigDecimal("0.0650"));
        yieldCurve.put(2, new BigDecimal("0.0670"));
        yieldCurve.put(3, new BigDecimal("0.0700"));
        yieldCurve.put(5, new BigDecimal("0.0725"));
        yieldCurve.put(7, new BigDecimal("0.0750"));
        yieldCurve.put(10, new BigDecimal("0.0780"));
    }

    @Override
    public BigDecimal getAnnualYield(
            LocalDate valuationDate,
            LocalDate maturityDate
    ) {
        Objects.requireNonNull(valuationDate);
        Objects.requireNonNull(maturityDate);

        if (!maturityDate.isAfter(valuationDate)) {
            throw new IllegalArgumentException(
                    "Maturity date must be after valuation date");
        }

        long days = ChronoUnit.DAYS.between(
                valuationDate, maturityDate);

        BigDecimal tenor = BigDecimal.valueOf(days)
                .divide(BigDecimal.valueOf(365), MC);

        int lowerTenor = yieldCurve.floorKey(
                tenor.setScale(0, RoundingMode.FLOOR).intValue());

        int upperTenor = yieldCurve.ceilingKey(
                tenor.setScale(0, RoundingMode.CEILING).intValue());

        if (tenor.compareTo(BigDecimal.ONE) <= 0) {
            return yieldCurve.firstEntry().getValue();
        }

        if (tenor.compareTo(BigDecimal.TEN) >= 0) {
            return yieldCurve.lastEntry().getValue();
        }

        if (lowerTenor == upperTenor) {
            return yieldCurve.get(lowerTenor);
        }

        BigDecimal lowerRate = yieldCurve.get(lowerTenor);
        BigDecimal upperRate = yieldCurve.get(upperTenor);

        BigDecimal weight = tenor
                .subtract(BigDecimal.valueOf(lowerTenor), MC)
                .divide(
                        BigDecimal.valueOf(upperTenor - lowerTenor),
                        MC);

        return lowerRate.add(
                upperRate.subtract(lowerRate, MC)
                        .multiply(weight, MC),
                MC);
    }
}
