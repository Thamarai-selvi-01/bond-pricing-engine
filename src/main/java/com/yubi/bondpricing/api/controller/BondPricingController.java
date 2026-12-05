
package com.yubi.bondpricing.api.controller;

import com.yubi.bondpricing.api.dto.BondPricingRequest;
import com.yubi.bondpricing.api.dto.BondPricingResponse;
import com.yubi.bondpricing.api.dto.YieldToMaturityRequest;
import com.yubi.bondpricing.api.dto.YieldToMaturityResponse;
import com.yubi.bondpricing.domain.Bond;
import com.yubi.bondpricing.pricing.BondPricingResult;
import com.yubi.bondpricing.pricing.BondPricingService;
import com.yubi.bondpricing.risk.YieldToMaturityCalculator;
import com.yubi.bondpricing.schedule.CashFlowGenerator;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/bonds")
public class BondPricingController {

    private final BondPricingService pricingService;
    private final CashFlowGenerator cashFlowGenerator;
    private final YieldToMaturityCalculator yieldToMaturityCalculator;

    public BondPricingController(
            BondPricingService pricingService,
            CashFlowGenerator cashFlowGenerator,
            YieldToMaturityCalculator yieldToMaturityCalculator
    ) {
        this.pricingService = pricingService;
        this.cashFlowGenerator = cashFlowGenerator;
        this.yieldToMaturityCalculator = yieldToMaturityCalculator;
    }

    @PostMapping("/price")
    public ResponseEntity<BondPricingResponse> priceBond(
            @Valid @RequestBody BondPricingRequest request
    ) {

        Bond bond = new Bond(
                request.bondId(),
                request.faceValue(),
                request.couponRate(),
                request.issueDate(),
                request.maturityDate(),
                request.frequency(),
                request.dayCountConvention()
        );

        BondPricingResult result = pricingService.price(
                bond,
                request.valuationDate(),
                request.annualYield()
        );

        return ResponseEntity.ok(
                BondPricingResponse.from(result)
        );
    }

    @PostMapping("/yield-to-maturity")
    public ResponseEntity<YieldToMaturityResponse> calculateYieldToMaturity(
            @Valid @RequestBody YieldToMaturityRequest request
    ) {

        Bond bond = new Bond(
                request.bondId(),
                request.faceValue(),
                request.couponRate(),
                request.issueDate(),
                request.maturityDate(),
                request.frequency(),
                request.dayCountConvention()
        );

        var cashFlows = cashFlowGenerator.generate(bond);

        BigDecimal yield = yieldToMaturityCalculator.calculate(
                cashFlows,
                request.valuationDate(),
                request.marketPrice(),
                bond.frequency().getPaymentsPerYear()
        );

        YieldToMaturityResponse response = new YieldToMaturityResponse(
                bond.bondId(),
                request.marketPrice(),
                yield
        );

        return ResponseEntity.ok(response);
    }
}
