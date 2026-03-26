package com.foodforall.lof.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class DonationRiskPredictionResponse {

    /**
     * Risk score between 0.0 (low risk) and 1.0 (high risk).
     */
    private double riskScore;

    /**
     * Human-readable label for the risk level, e.g. LOW, MEDIUM, HIGH.
     */
    private String riskLabel;

    /**
     * Short explanation of how the score was derived.
     */
    private String explanation;
}

