package com.rbihub.loanevaluator.service;

import com.rbihub.loanevaluator.domain.EmploymentType;
import com.rbihub.loanevaluator.domain.RiskBand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InterestRateCalculatorTest {

    private InterestRateCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new InterestRateCalculator();
    }

    @Test
    @DisplayName("LOW risk, SALARIED, small loan: base rate only (12%)")
    void lowRiskSalariedSmallLoan() {
        BigDecimal rate = calculator.calculate(RiskBand.LOW, EmploymentType.SALARIED, new BigDecimal("500000"));
        assertEquals(new BigDecimal("12.00"), rate);
    }

    @Test
    @DisplayName("MEDIUM risk, SALARIED, small loan: 12 + 1.5 = 13.5%")
    void mediumRiskSalariedSmallLoan() {
        BigDecimal rate = calculator.calculate(RiskBand.MEDIUM, EmploymentType.SALARIED, new BigDecimal("500000"));
        assertEquals(new BigDecimal("13.50"), rate);
    }

    @Test
    @DisplayName("HIGH risk, SELF_EMPLOYED, large loan: 12 + 3 + 1 + 0.5 = 16.5%")
    void highRiskSelfEmployedLargeLoan() {
        BigDecimal rate = calculator.calculate(RiskBand.HIGH, EmploymentType.SELF_EMPLOYED, new BigDecimal("2000000"));
        assertEquals(new BigDecimal("16.50"), rate);
    }

    @Test
    @DisplayName("LOW risk, SELF_EMPLOYED, large loan: 12 + 0 + 1 + 0.5 = 13.5%")
    void lowRiskSelfEmployedLargeLoan() {
        BigDecimal rate = calculator.calculate(RiskBand.LOW, EmploymentType.SELF_EMPLOYED, new BigDecimal("1500000"));
        assertEquals(new BigDecimal("13.50"), rate);
    }

    @Test
    @DisplayName("Loan exactly at 10,00,000 should not get size premium")
    void loanAtBoundaryShouldNotGetPremium() {
        BigDecimal rate = calculator.calculate(RiskBand.LOW, EmploymentType.SALARIED, new BigDecimal("1000000"));
        assertEquals(new BigDecimal("12.00"), rate);
    }

    @Test
    @DisplayName("Loan above 10,00,000 should get 0.5% size premium")
    void loanAboveBoundaryShouldGetPremium() {
        BigDecimal rate = calculator.calculate(RiskBand.LOW, EmploymentType.SALARIED, new BigDecimal("1000001"));
        assertEquals(new BigDecimal("12.50"), rate);
    }
}
