
package com.yubi.bondpricing.config;

import com.yubi.bondpricing.convention.DayCountCalculator;
import com.yubi.bondpricing.pricing.AccruedInterestCalculator;
import com.yubi.bondpricing.pricing.BondPricingService;
import com.yubi.bondpricing.pricing.PresentValueCalculator;
import com.yubi.bondpricing.risk.BondRiskCalculator;
import com.yubi.bondpricing.risk.YieldToMaturityCalculator;
import com.yubi.bondpricing.schedule.CashFlowGenerator;
import com.yubi.bondpricing.marketdata.MarketDataProvider;
import com.yubi.bondpricing.marketdata.SampleMarketDataProvider;
import com.yubi.bondpricing.demand.PriceElasticityCalculator;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PricingConfiguration {

    @Bean
    public DayCountCalculator dayCountCalculator() {
        return new DayCountCalculator();
    }

    @Bean
    public CashFlowGenerator cashFlowGenerator() {
        return new CashFlowGenerator();
    }

    @Bean
    public PresentValueCalculator presentValueCalculator() {
        return new PresentValueCalculator();
    }

    @Bean
    public AccruedInterestCalculator accruedInterestCalculator(
            DayCountCalculator dayCountCalculator
    ) {
        return new AccruedInterestCalculator(dayCountCalculator);
    }

    @Bean
    public BondRiskCalculator bondRiskCalculator() {
        return new BondRiskCalculator();
    }

    @Bean
    public YieldToMaturityCalculator yieldToMaturityCalculator(
            PresentValueCalculator presentValueCalculator
    ) {
        return new YieldToMaturityCalculator(presentValueCalculator);
    }

    @Bean
    public BondPricingService bondPricingService(
            CashFlowGenerator cashFlowGenerator,
            PresentValueCalculator presentValueCalculator,
            AccruedInterestCalculator accruedInterestCalculator,
            BondRiskCalculator bondRiskCalculator
    ) {
        return new BondPricingService(
                cashFlowGenerator,
                presentValueCalculator,
                accruedInterestCalculator,
                bondRiskCalculator
        );
    }
    @Bean
public MarketDataProvider marketDataProvider() {
    return new SampleMarketDataProvider();
}

@Bean
public PriceElasticityCalculator priceElasticityCalculator() {
    return new PriceElasticityCalculator();
}
}

