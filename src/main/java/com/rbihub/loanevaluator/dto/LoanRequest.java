package com.rbihub.loanevaluator.dto;

import com.rbihub.loanevaluator.domain.LoanPurpose;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record LoanRequest(

        @NotNull(message = "Loan amount is required")
        @Min(value = 10000, message = "Loan amount must be at least 10,000")
        @Max(value = 5000000, message = "Loan amount must not exceed 50,00,000")
        Double amount,

        @NotNull(message = "Tenure is required")
        @Min(value = 6, message = "Tenure must be at least 6 months")
        @Max(value = 360, message = "Tenure must not exceed 360 months")
        Integer tenureMonths,

        @NotNull(message = "Loan purpose is required")
        LoanPurpose purpose
) {
}
