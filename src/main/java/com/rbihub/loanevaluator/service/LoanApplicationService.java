package com.rbihub.loanevaluator.service;

import com.rbihub.loanevaluator.domain.ApplicationStatus;
import com.rbihub.loanevaluator.domain.LoanApplication;
import com.rbihub.loanevaluator.domain.RiskBand;
import com.rbihub.loanevaluator.dto.ApplicantRequest;
import com.rbihub.loanevaluator.dto.LoanApplicationRequest;
import com.rbihub.loanevaluator.dto.LoanApplicationResponse;
import com.rbihub.loanevaluator.dto.LoanRequest;
import com.rbihub.loanevaluator.dto.OfferResponse;
import com.rbihub.loanevaluator.repository.LoanApplicationRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class LoanApplicationService {

    private static final BigDecimal OFFER_EMI_INCOME_RATIO_LIMIT = new BigDecimal("0.50");

    private final EligibilityEvaluator eligibilityEvaluator;
    private final RiskClassifier riskClassifier;
    private final InterestRateCalculator interestRateCalculator;
    private final EmiCalculator emiCalculator;
    private final LoanApplicationRepository repository;

    public LoanApplicationService(EligibilityEvaluator eligibilityEvaluator,
                                   RiskClassifier riskClassifier,
                                   InterestRateCalculator interestRateCalculator,
                                   EmiCalculator emiCalculator,
                                   LoanApplicationRepository repository) {
        this.eligibilityEvaluator = eligibilityEvaluator;
        this.riskClassifier = riskClassifier;
        this.interestRateCalculator = interestRateCalculator;
        this.emiCalculator = emiCalculator;
        this.repository = repository;
    }

    public LoanApplicationResponse evaluate(LoanApplicationRequest request) {
        ApplicantRequest applicant = request.applicant();
        LoanRequest loan = request.loan();

        BigDecimal loanAmount = BigDecimal.valueOf(loan.amount());
        BigDecimal monthlyIncome = BigDecimal.valueOf(applicant.monthlyIncome());

        // Step 1: Check eligibility
        List<String> rejectionReasons = eligibilityEvaluator.evaluate(
                applicant.creditScore(),
                applicant.age(),
                loan.tenureMonths(),
                loanAmount,
                monthlyIncome
        );

        // Build and persist the entity
        LoanApplication entity = buildEntity(applicant, loan, loanAmount, monthlyIncome);

        if (!rejectionReasons.isEmpty()) {
            return buildRejectedResponse(entity, rejectionReasons);
        }

        // Step 2: Classify risk
        RiskBand riskBand = riskClassifier.classify(applicant.creditScore());

        // Step 3: Calculate final interest rate
        BigDecimal interestRate = interestRateCalculator.calculate(riskBand, applicant.employmentType(), loanAmount);

        // Step 4: Calculate EMI with final interest rate
        BigDecimal emi = emiCalculator.calculateEmi(loanAmount, interestRate, loan.tenureMonths());

        // Step 5: Check if EMI <= 50% of monthly income for offer generation
        BigDecimal maxOfferEmi = monthlyIncome.multiply(OFFER_EMI_INCOME_RATIO_LIMIT)
                .setScale(2, RoundingMode.HALF_UP);

        if (emi.compareTo(maxOfferEmi) > 0) {
            rejectionReasons = List.of("EMI_EXCEEDS_50_PERCENT_FOR_OFFER");
            return buildRejectedResponse(entity, rejectionReasons);
        }

        // Step 6: Generate offer
        BigDecimal totalPayable = emiCalculator.calculateTotalPayable(emi, loan.tenureMonths());

        return buildApprovedResponse(entity, riskBand, interestRate, emi, totalPayable, loan.tenureMonths());
    }

    private LoanApplication buildEntity(ApplicantRequest applicant, LoanRequest loan,
                                         BigDecimal loanAmount, BigDecimal monthlyIncome) {
        LoanApplication entity = new LoanApplication();
        entity.setApplicantName(applicant.name());
        entity.setAge(applicant.age());
        entity.setMonthlyIncome(monthlyIncome);
        entity.setEmploymentType(applicant.employmentType());
        entity.setCreditScore(applicant.creditScore());
        entity.setLoanAmount(loanAmount);
        entity.setTenureMonths(loan.tenureMonths());
        entity.setPurpose(loan.purpose());
        return entity;
    }

    private LoanApplicationResponse buildRejectedResponse(LoanApplication entity, List<String> rejectionReasons) {
        entity.setStatus(ApplicationStatus.REJECTED);
        entity.setRejectionReasons(String.join(",", rejectionReasons));
        LoanApplication saved = repository.save(entity);

        return new LoanApplicationResponse(
                saved.getId(),
                ApplicationStatus.REJECTED,
                null,
                null,
                rejectionReasons
        );
    }

    private LoanApplicationResponse buildApprovedResponse(LoanApplication entity, RiskBand riskBand,
                                                           BigDecimal interestRate, BigDecimal emi,
                                                           BigDecimal totalPayable, int tenureMonths) {
        entity.setStatus(ApplicationStatus.APPROVED);
        entity.setRiskBand(riskBand);
        entity.setInterestRate(interestRate);
        entity.setEmi(emi);
        entity.setTotalPayable(totalPayable);
        LoanApplication saved = repository.save(entity);

        OfferResponse offer = new OfferResponse(interestRate, tenureMonths, emi, totalPayable);

        return new LoanApplicationResponse(
                saved.getId(),
                ApplicationStatus.APPROVED,
                riskBand,
                offer,
                null
        );
    }
}
