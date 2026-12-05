
package com.yubi.bondpricing.pricing;

import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.domain.model.CashFlow;
import com.yubi.bondpricing.risk.BondRiskCalculator;
import com.yubi.bondpricing.risk.BondRiskMetrics;
import com.yubi.bondpricing.schedule.CashFlowGenerator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public class BondPricingService {

    private final CashFlowGenerator cashFlowGenerator;
    private final PresentValueCalculator presentValueCalculator;
    private final AccruedInterestCalculator accruedInterestCalculator;
    private final BondRiskCalculator bondRiskCalculator;

    public BondPricingService(
            CashFlowGenerator cashFlowGenerator,
            PresentValueCalculator presentValueCalculator,
            AccruedInterestCalculator accruedInterestCalculator,
            BondRiskCalculator bondRiskCalculator
    ) {
        this.cashFlowGenerator = Objects.requireNonNull(cashFlowGenerator);
        this.presentValueCalculator = Objects.requireNonNull(presentValueCalculator);
        this.accruedInterestCalculator = Objects.requireNonNull(accruedInterestCalculator);
        this.bondRiskCalculator = Objects.requireNonNull(bondRiskCalculator);
    }

    public BondPricingResult price(
            Bond bond,
            LocalDate valuationDate,
            BigDecimal annualYield
    ) {
        Objects.requireNonNull(bond, "Bond cannot be null");
        Objects.requireNonNull(valuationDate, "Valuation date cannot be null");
        Objects.requireNonNull(annualYield, "Yield cannot be null");

        if (valuationDate.isBefore(bond.issueDate())
                || valuationDate.isAfter(bond.maturityDate())) {
            throw new IllegalArgumentException(
                    "Valuation date must be within bond lifetime");
        }

        List<CashFlow> cashFlows = cashFlowGenerator.generate(bond);

        BigDecimal dirtyPrice = presentValueCalculator.calculate(
                cashFlows,
                valuationDate,
                annualYield,
                bond.frequency().getPaymentsPerYear()
        );

        BigDecimal accruedInterest = accruedInterestCalculator.calculate(
                bond,
                valuationDate
        );

        BigDecimal cleanPrice = dirtyPrice
                .subtract(accruedInterest)
                .setScale(8, RoundingMode.HALF_EVEN);

        BondRiskMetrics riskMetrics = bondRiskCalculator.calculate(
                cashFlows,
                valuationDate,
                annualYield,
                bond.frequency().getPaymentsPerYear()
        );

        return new BondPricingResult(
                dirtyPrice,
                accruedInterest,
                cleanPrice,
                riskMetrics
        );
    }
}
