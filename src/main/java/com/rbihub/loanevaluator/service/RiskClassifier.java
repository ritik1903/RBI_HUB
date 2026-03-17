package com.rbihub.loanevaluator.service;

import com.rbihub.loanevaluator.domain.RiskBand;
import org.springframework.stereotype.Component;

@Component
public class RiskClassifier {

    /**
     * Classifies risk band based on credit score.
     * 750+     -> LOW
     * 650-749  -> MEDIUM
     * 600-649  -> HIGH
     */
    public RiskBand classify(int creditScore) {
        if (creditScore >= 750) {
            return RiskBand.LOW;
        } else if (creditScore >= 650) {
            return RiskBand.MEDIUM;
        } else {
            return RiskBand.HIGH;
        }
    }
}
