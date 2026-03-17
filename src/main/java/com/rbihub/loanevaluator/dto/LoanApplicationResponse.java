package com.rbihub.loanevaluator.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.rbihub.loanevaluator.domain.ApplicationStatus;
import com.rbihub.loanevaluator.domain.RiskBand;

import java.util.List;
import java.util.UUID;

public record LoanApplicationResponse(
        UUID applicationId,
        ApplicationStatus status,
        RiskBand riskBand,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        OfferResponse offer,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        List<String> rejectionReasons
) {
}
