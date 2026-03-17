package com.rbihub.loanevaluator.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EligibilityEvaluatorTest {

    private EligibilityEvaluator evaluator;

    @BeforeEach
    void setUp() {
        EmiCalculator emiCalculator = new EmiCalculator();
        evaluator = new EligibilityEvaluator(emiCalculator);
    }

    @Test
    @DisplayName("Eligible applicant should have no rejection reasons")
    void eligibleApplicantShouldPass() {
        List<String> reasons = evaluator.evaluate(
                720, 30, 36,
                new BigDecimal("500000"),
                new BigDecimal("75000")
        );
        assertTrue(reasons.isEmpty());
    }

    @Test
    @DisplayName("Credit score below 600 should be rejected")
    void lowCreditScoreShouldBeRejected() {
        List<String> reasons = evaluator.evaluate(
                550, 30, 36,
                new BigDecimal("500000"),
                new BigDecimal("75000")
        );
        assertTrue(reasons.contains("CREDIT_SCORE_BELOW_600"));
    }

    @Test
    @DisplayName("Age + tenure exceeding 65 should be rejected")
    void ageTenureLimitShouldBeRejected() {
        // Age 55, tenure 132 months (11 years) = 55 + 11 = 66 > 65
        List<String> reasons = evaluator.evaluate(
                720, 55, 132,
                new BigDecimal("500000"),
                new BigDecimal("200000")
        );
        assertTrue(reasons.contains("AGE_TENURE_LIMIT_EXCEEDED"));
    }

    @Test
    @DisplayName("Age + tenure exactly 65 should pass")
    void ageTenureExactlyAtLimitShouldPass() {
        // Age 53, tenure 144 months (12 years) = 53 + 12 = 65
        List<String> reasons = evaluator.evaluate(
                720, 53, 144,
                new BigDecimal("500000"),
                new BigDecimal("200000")
        );
        assertTrue(!reasons.contains("AGE_TENURE_LIMIT_EXCEEDED"));
    }

    @Test
    @DisplayName("EMI exceeding 60% of income should be rejected")
    void highEmiShouldBeRejected() {
        // High loan with low income
        List<String> reasons = evaluator.evaluate(
                720, 30, 12,
                new BigDecimal("5000000"),
                new BigDecimal("50000")
        );
        assertTrue(reasons.contains("EMI_EXCEEDS_60_PERCENT"));
    }

    @Test
    @DisplayName("Multiple rejection reasons can be returned")
    void multipleRejectionReasons() {
        List<String> reasons = evaluator.evaluate(
                500, 60, 120,
                new BigDecimal("5000000"),
                new BigDecimal("30000")
        );
        assertTrue(reasons.size() >= 2);
        assertTrue(reasons.contains("CREDIT_SCORE_BELOW_600"));
        assertTrue(reasons.contains("AGE_TENURE_LIMIT_EXCEEDED"));
    }
}
