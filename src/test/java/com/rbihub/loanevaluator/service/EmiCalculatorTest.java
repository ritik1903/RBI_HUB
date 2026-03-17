package com.rbihub.loanevaluator.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmiCalculatorTest {

    private EmiCalculator emiCalculator;

    @BeforeEach
    void setUp() {
        emiCalculator = new EmiCalculator();
    }

    @Test
    @DisplayName("Calculate EMI for 500000 at 12% for 36 months")
    void shouldCalculateEmiCorrectly() {
        BigDecimal principal = new BigDecimal("500000");
        BigDecimal annualRate = new BigDecimal("12.00");
        int tenure = 36;

        BigDecimal emi = emiCalculator.calculateEmi(principal, annualRate, tenure);

        // Expected EMI for 500000 at 12% for 36 months ≈ 16607.15
        assertEquals(new BigDecimal("16607.15"), emi);
    }

    @Test
    @DisplayName("Calculate EMI for 1000000 at 13.5% for 60 months")
    void shouldCalculateEmiForLargerLoan() {
        BigDecimal principal = new BigDecimal("1000000");
        BigDecimal annualRate = new BigDecimal("13.50");
        int tenure = 60;

        BigDecimal emi = emiCalculator.calculateEmi(principal, annualRate, tenure);

        // EMI should be positive and reasonable (approximately 23,000-24,000)
        assertTrue(emi.compareTo(BigDecimal.ZERO) > 0);
        assertTrue(emi.compareTo(new BigDecimal("22000")) > 0);
        assertTrue(emi.compareTo(new BigDecimal("25000")) < 0);
    }

    @Test
    @DisplayName("Calculate EMI for minimum loan amount and tenure")
    void shouldCalculateEmiForMinimumValues() {
        BigDecimal principal = new BigDecimal("10000");
        BigDecimal annualRate = new BigDecimal("12.00");
        int tenure = 6;

        BigDecimal emi = emiCalculator.calculateEmi(principal, annualRate, tenure);

        assertTrue(emi.compareTo(BigDecimal.ZERO) > 0);
        assertTrue(emi.compareTo(principal) < 0);
    }

    @Test
    @DisplayName("Calculate total payable amount")
    void shouldCalculateTotalPayable() {
        BigDecimal emi = new BigDecimal("16607.15");
        int tenure = 36;

        BigDecimal totalPayable = emiCalculator.calculateTotalPayable(emi, tenure);

        assertEquals(new BigDecimal("597857.40"), totalPayable);
    }

    @Test
    @DisplayName("EMI for higher interest rate should be higher")
    void higherRateShouldProduceHigherEmi() {
        BigDecimal principal = new BigDecimal("500000");
        int tenure = 36;

        BigDecimal emiLow = emiCalculator.calculateEmi(principal, new BigDecimal("12.00"), tenure);
        BigDecimal emiHigh = emiCalculator.calculateEmi(principal, new BigDecimal("15.00"), tenure);

        assertTrue(emiHigh.compareTo(emiLow) > 0);
    }
}
