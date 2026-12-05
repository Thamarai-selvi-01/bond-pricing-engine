
package com.yubi.bondpricing.api.controller;

import tools.jackson.databind.ObjectMapper;
import com.yubi.bondpricing.api.dto.BondPricingRequest;
import com.yubi.bondpricing.config.PricingConfiguration;
import com.yubi.bondpricing.domain.CouponFrequency;
import com.yubi.bondpricing.domain.DayCountConvention;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class BondPricingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldReturnBondPricingAndRiskMetrics() throws Exception {

        BondPricingRequest request = new BondPricingRequest(
                "BOND001",
                new BigDecimal("1000"),
                new BigDecimal("0.08"),
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2030, 1, 1),
                CouponFrequency.SEMIANNUAL,
                DayCountConvention.ACTUAL_365_FIXED,
                LocalDate.of(2026, 1, 1),
                new BigDecimal("0.075")
        );

        mockMvc.perform(post("/api/v1/bonds/price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dirtyPrice").exists())
                .andExpect(jsonPath("$.cleanPrice").exists())
                .andExpect(jsonPath("$.accruedInterest").exists())
                .andExpect(jsonPath("$.macaulayDuration").exists())
                .andExpect(jsonPath("$.modifiedDuration").exists())
                .andExpect(jsonPath("$.convexity").exists());
    }

    @Test
    void shouldRejectNegativeFaceValue() throws Exception {

        String request = """
                {
                  "bondId": "BOND002",
                  "faceValue": -1000,
                  "couponRate": 0.08,
                  "issueDate": "2025-01-01",
                  "maturityDate": "2030-01-01",
                  "frequency": "SEMIANNUAL",
                  "dayCountConvention": "ACTUAL_365_FIXED",
                  "valuationDate": "2026-01-01",
                  "annualYield": 0.075
                }
                """;

        mockMvc.perform(post("/api/v1/bonds/price")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }


@Test
void shouldCalculateYieldToMaturitySuccessfully() throws Exception {

    String request = """
            {
              "bondId": "BOND001",
              "faceValue": 1000,
              "couponRate": 0.08,
              "issueDate": "2025-01-01",
              "maturityDate": "2030-01-01",
              "frequency": "SEMIANNUAL",
              "dayCountConvention": "ACTUAL_365_FIXED",
              "valuationDate": "2026-01-01",
              "marketPrice": 1016.87324582
            }
            """;

    mockMvc.perform(post("/api/v1/bonds/yield-to-maturity")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(request))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.bondId").value("BOND001"))
            .andExpect(jsonPath("$.marketPrice").value(1016.87324582))
            .andExpect(jsonPath("$.yieldToMaturity").value(
                    org.hamcrest.Matchers.closeTo(0.075, 0.000001)));
}

@Test
void shouldRejectInvalidMarketPrice() throws Exception {

    String request = """
            {
              "bondId": "BOND001",
              "faceValue": 1000,
              "couponRate": 0.08,
              "issueDate": "2025-01-01",
              "maturityDate": "2030-01-01",
              "frequency": "SEMIANNUAL",
              "dayCountConvention": "ACTUAL_365_FIXED",
              "valuationDate": "2026-01-01",
              "marketPrice": -100
            }
            """;

    mockMvc.perform(post("/api/v1/bonds/yield-to-maturity")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(request))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
}

}

