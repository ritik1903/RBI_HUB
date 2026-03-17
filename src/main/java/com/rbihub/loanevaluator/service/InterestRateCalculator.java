package com.rbihub.loanevaluator.service;

import com.rbihub.loanevaluator.domain.EmploymentType;
import com.rbihub.loanevaluator.domain.RiskBand;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class InterestRateCalculator {

    private static final BigDecimal BASE_RATE = new BigDecimal("12.00");
    private static final BigDecimal LOAN_SIZE_THRESHOLD = new BigDecimal("1000000");

    /**
     * Final Interest Rate = Base Rate + Risk Premium + Employment Premium + Loan Size Premium
     */
    public BigDecimal calculate(RiskBand riskBand, EmploymentType employmentType, BigDecimal loanAmount) {
        BigDecimal rate = BASE_RATE;

        // Risk Premium
        rate = rate.add(getRiskPremium(riskBand));

        // Employment Premium
        rate = rate.add(getEmploymentPremium(employmentType));

        // Loan Size Premium
        rate = rate.add(getLoanSizePremium(loanAmount));

        return rate.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal getRiskPremium(RiskBand riskBand) {
        return switch (riskBand) {
            case LOW -> BigDecimal.ZERO;
            case MEDIUM -> new BigDecimal("1.50");
            case HIGH -> new BigDecimal("3.00");
        };
    }

    private BigDecimal getEmploymentPremium(EmploymentType employmentType) {
        return switch (employmentType) {
            case SALARIED -> BigDecimal.ZERO;
            case SELF_EMPLOYED -> new BigDecimal("1.00");
        };
    }

    private BigDecimal getLoanSizePremium(BigDecimal loanAmount) {
        if (loanAmount.compareTo(LOAN_SIZE_THRESHOLD) > 0) {
            return new BigDecimal("0.50");
        }
        return BigDecimal.ZERO;
    }
}
