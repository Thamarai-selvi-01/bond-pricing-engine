
package com.yubi.bondpricing.convention;

import com.yubi.bondpricing.domain.DayCountConvention;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class DayCountCalculator {

    public double yearFraction(
            LocalDate startDate,
            LocalDate endDate,
            DayCountConvention convention
    ) {
        Objects.requireNonNull(startDate, "Start date cannot be null");
        Objects.requireNonNull(endDate, "End date cannot be null");
        Objects.requireNonNull(convention, "Convention cannot be null");

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date");
        }

        return switch (convention) {
            case ACTUAL_365_FIXED ->
                    actualDays(startDate, endDate) / 365.0;

            case ACTUAL_360 ->
                    actualDays(startDate, endDate) / 360.0;

            case THIRTY_360_US ->
                    thirty360Us(startDate, endDate) / 360.0;

            case ACTUAL_ACTUAL_ISDA ->
                    actualActualIsda(startDate, endDate);
        };
    }

    private long actualDays(
            LocalDate startDate,
            LocalDate endDate
    ) {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    private long thirty360Us(
            LocalDate startDate,
            LocalDate endDate
    ) {
        int d1 = startDate.getDayOfMonth();
        int d2 = endDate.getDayOfMonth();

        int m1 = startDate.getMonthValue();
        int m2 = endDate.getMonthValue();

        int y1 = startDate.getYear();
        int y2 = endDate.getYear();

        if (d1 == 31) {
            d1 = 30;
        }

        if (d2 == 31 && d1 == 30) {
            d2 = 30;
        }

        return (long) (y2 - y1) * 360
                + (long) (m2 - m1) * 30
                + (d2 - d1);
    }

    private double actualActualIsda(
            LocalDate startDate,
            LocalDate endDate
    ) {
        if (startDate.equals(endDate)) {
            return 0.0;
        }

        double yearFraction = 0.0;
        LocalDate currentDate = startDate;

        while (currentDate.isBefore(endDate)) {

            LocalDate nextYear = LocalDate.of(
                    currentDate.getYear() + 1,
                    1,
                    1
            );

            LocalDate periodEnd = endDate.isBefore(nextYear)
                    ? endDate
                    : nextYear;

            long days = actualDays(currentDate, periodEnd);

            int daysInYear = currentDate.isLeapYear()
                    ? 366
                    : 365;

            yearFraction += (double) days / daysInYear;

            currentDate = periodEnd;
        }

        return yearFraction;
    }
}
