package com.rbihub.loanevaluator.service;

import com.rbihub.loanevaluator.domain.RiskBand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RiskClassifierTest {

    private RiskClassifier riskClassifier;

    @BeforeEach
    void setUp() {
        riskClassifier = new RiskClassifier();
    }

    @ParameterizedTest
    @CsvSource({
            "750, LOW",
            "800, LOW",
            "900, LOW",
            "650, MEDIUM",
            "700, MEDIUM",
            "749, MEDIUM",
            "600, HIGH",
            "625, HIGH",
            "649, HIGH"
    })
    @DisplayName("Classify risk band based on credit score")
    void shouldClassifyRiskBandCorrectly(int creditScore, RiskBand expectedBand) {
        assertEquals(expectedBand, riskClassifier.classify(creditScore));
    }

    @Test
    @DisplayName("Credit score at boundary 750 should be LOW risk")
    void boundaryAt750ShouldBeLow() {
        assertEquals(RiskBand.LOW, riskClassifier.classify(750));
    }

    @Test
    @DisplayName("Credit score at boundary 650 should be MEDIUM risk")
    void boundaryAt650ShouldBeMedium() {
        assertEquals(RiskBand.MEDIUM, riskClassifier.classify(650));
    }

    @Test
    @DisplayName("Credit score at boundary 600 should be HIGH risk")
    void boundaryAt600ShouldBeHigh() {
        assertEquals(RiskBand.HIGH, riskClassifier.classify(600));
    }
}
