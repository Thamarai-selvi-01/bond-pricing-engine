package com.yubi.bondpricing.domain;

public enum CouponFrequency {
    ANNUAL(1),
    SEMIANNUAL(2),
    QUARTERLY(4),
    MONTHLY(12);

    private final int paymentsPerYear;

    CouponFrequency(int paymentsPerYear) {
        this.paymentsPerYear = paymentsPerYear;
    }

    public int getPaymentsPerYear() {
        return paymentsPerYear;
    }
}