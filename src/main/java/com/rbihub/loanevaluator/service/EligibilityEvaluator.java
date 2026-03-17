package com.rbihub.loanevaluator.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Component
public class EligibilityEvaluator {

    private static final BigDecimal BASE_ANNUAL_RATE = new BigDecimal("12.00");
    private static final BigDecimal EMI_INCOME_RATIO_LIMIT = new BigDecimal("0.60");
    private static final int AGE_TENURE_LIMIT = 65;

    private final EmiCalculator emiCalculator;

    public EligibilityEvaluator(EmiCalculator emiCalculator) {
        this.emiCalculator = emiCalculator;
    }

    /**
     * Evaluates eligibility based on business rules:
     * - Credit score must be >= 600
     * - Age + tenure (in years) must be <= 65
     * - EMI must not exceed 60% of monthly income (using base rate of 12%)
     *
     * @return list of rejection reasons (empty if eligible)
     */
    public List<String> evaluate(int creditScore, int age, int tenureMonths,
                                  BigDecimal loanAmount, BigDecimal monthlyIncome) {
        List<String> rejectionReasons = new ArrayList<>();

        // Rule 1: Credit score check
        if (creditScore < 600) {
            rejectionReasons.add("CREDIT_SCORE_BELOW_600");
        }

        // Rule 2: Age + tenure limit
        int tenureYears = (int) Math.ceil(tenureMonths / 12.0);
        if (age + tenureYears > AGE_TENURE_LIMIT) {
            rejectionReasons.add("AGE_TENURE_LIMIT_EXCEEDED");
        }

        // Rule 3: EMI > 60% of monthly income (using base rate for eligibility check)
        BigDecimal emi = emiCalculator.calculateEmi(loanAmount, BASE_ANNUAL_RATE, tenureMonths);
        BigDecimal maxAllowedEmi = monthlyIncome.multiply(EMI_INCOME_RATIO_LIMIT)
                .setScale(2, RoundingMode.HALF_UP);

        if (emi.compareTo(maxAllowedEmi) > 0) {
            rejectionReasons.add("EMI_EXCEEDS_60_PERCENT");
        }

        return rejectionReasons;
    }
}
