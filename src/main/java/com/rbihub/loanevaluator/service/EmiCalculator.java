package com.rbihub.loanevaluator.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

@Component
public class EmiCalculator {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
    private static final BigDecimal TWELVE = BigDecimal.valueOf(12);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    /**
     * Calculates EMI using the standard formula:
     * EMI = P * r * (1+r)^n / ((1+r)^n - 1)
     *
     * @param principal       loan amount
     * @param annualRatePercent annual interest rate in percentage (e.g., 12 for 12%)
     * @param tenureMonths    tenure in months
     * @return EMI amount rounded to 2 decimal places
     */
    public BigDecimal calculateEmi(BigDecimal principal, BigDecimal annualRatePercent, int tenureMonths) {
        // Monthly interest rate: r = annualRate / 12 / 100
        BigDecimal monthlyRate = annualRatePercent
                .divide(TWELVE, 10, ROUNDING)
                .divide(HUNDRED, 10, ROUNDING);

        // (1 + r)^n
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal onePlusRPowerN = onePlusR.pow(tenureMonths, new MathContext(15));

        // EMI = P * r * (1+r)^n / ((1+r)^n - 1)
        BigDecimal numerator = principal.multiply(monthlyRate).multiply(onePlusRPowerN);
        BigDecimal denominator = onePlusRPowerN.subtract(BigDecimal.ONE);

        return numerator.divide(denominator, SCALE, ROUNDING);
    }

    /**
     * Calculates total payable amount over the loan tenure.
     */
    public BigDecimal calculateTotalPayable(BigDecimal emi, int tenureMonths) {
        return emi.multiply(BigDecimal.valueOf(tenureMonths)).setScale(SCALE, ROUNDING);
    }
}
