package com.rbihub.loanevaluator.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.rbihub.loanevaluator.domain.ApplicationStatus;
import com.rbihub.loanevaluator.domain.RiskBand;

import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record LoanApplicationResponse(
        UUID applicationId,
        ApplicationStatus status,
        RiskBand riskBand,
        OfferResponse offer,
        List<String> rejectionReasons
) {
}
