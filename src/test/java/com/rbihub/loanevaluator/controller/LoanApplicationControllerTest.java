package com.rbihub.loanevaluator.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class LoanApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Approved application returns 200 with offer details")
    void shouldApproveEligibleApplication() throws Exception {
        String requestBody = """
                {
                    "applicant": {
                        "name": "Ritik Gupta",
                        "age": 30,
                        "monthlyIncome": 75000,
                        "employmentType": "SALARIED",
                        "creditScore": 720
                    },
                    "loan": {
                        "amount": 500000,
                        "tenureMonths": 36,
                        "purpose": "PERSONAL"
                    }
                }
                """;

        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationId").exists())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.riskBand").value("MEDIUM"))
                .andExpect(jsonPath("$.offer.interestRate").isNumber())
                .andExpect(jsonPath("$.offer.tenureMonths").value(36))
                .andExpect(jsonPath("$.offer.emi").isNumber())
                .andExpect(jsonPath("$.offer.totalPayable").isNumber());
    }

    @Test
    @DisplayName("Rejected application returns rejection reasons")
    void shouldRejectLowCreditScore() throws Exception {
        String requestBody = """
                {
                    "applicant": {
                        "name": "Test User",
                        "age": 30,
                        "monthlyIncome": 75000,
                        "employmentType": "SALARIED",
                        "creditScore": 500
                    },
                    "loan": {
                        "amount": 500000,
                        "tenureMonths": 36,
                        "purpose": "PERSONAL"
                    }
                }
                """;

        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.rejectionReasons").isArray())
                .andExpect(jsonPath("$.rejectionReasons[0]").value("CREDIT_SCORE_BELOW_600"));
    }

    @Test
    @DisplayName("Invalid request returns 400 with error messages")
    void shouldReturnBadRequestForInvalidInput() throws Exception {
        String requestBody = """
                {
                    "applicant": {
                        "name": "",
                        "age": 15,
                        "monthlyIncome": -1000,
                        "employmentType": "SALARIED",
                        "creditScore": 200
                    },
                    "loan": {
                        "amount": 5000,
                        "tenureMonths": 3,
                        "purpose": "PERSONAL"
                    }
                }
                """;

        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(3)));
    }

    @Test
    @DisplayName("Missing required fields returns 400")
    void shouldReturnBadRequestForMissingFields() throws Exception {
        String requestBody = """
                {
                    "applicant": {
                        "name": "Test"
                    },
                    "loan": {
                        "amount": 500000
                    }
                }
                """;

        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }

    @Test
    @DisplayName("Age + tenure exceeding 65 should be rejected")
    void shouldRejectWhenAgeTenureExceedsLimit() throws Exception {
        String requestBody = """
                {
                    "applicant": {
                        "name": "Senior Applicant",
                        "age": 55,
                        "monthlyIncome": 200000,
                        "employmentType": "SALARIED",
                        "creditScore": 750
                    },
                    "loan": {
                        "amount": 500000,
                        "tenureMonths": 132,
                        "purpose": "HOME"
                    }
                }
                """;

        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.rejectionReasons[0]").value("AGE_TENURE_LIMIT_EXCEEDED"));
    }

    @Test
    @DisplayName("Self-employed with high-risk gets higher interest rate")
    void shouldApplyAllPremiumsForSelfEmployedHighRisk() throws Exception {
        String requestBody = """
                {
                    "applicant": {
                        "name": "Self Employed User",
                        "age": 30,
                        "monthlyIncome": 200000,
                        "employmentType": "SELF_EMPLOYED",
                        "creditScore": 620
                    },
                    "loan": {
                        "amount": 500000,
                        "tenureMonths": 60,
                        "purpose": "AUTO"
                    }
                }
                """;

        mockMvc.perform(post("/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"))
                .andExpect(jsonPath("$.riskBand").value("HIGH"))
                .andExpect(jsonPath("$.offer.interestRate").value(16.00));
    }
}
