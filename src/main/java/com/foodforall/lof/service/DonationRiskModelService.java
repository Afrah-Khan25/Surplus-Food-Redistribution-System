package com.foodforall.lof.service;

import com.foodforall.lof.dto.DonationRiskPredictionResponse;
import com.foodforall.lof.entity.Donation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class DonationRiskModelService {

    /**
     * Very simple heuristic "model" that estimates spoilage / urgency risk for a donation
     * based on expiry date and food condition. This is intentionally lightweight and
     * self-contained so it does not affect the rest of the system.
     */
    public DonationRiskPredictionResponse predict(Donation donation) {
        double score = 0.2; // base risk
        StringBuilder explanation = new StringBuilder("Base risk: 0.20");

        // Factor 1: expiry date proximity
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate expiry = donation.getExpiryDate();
        if (expiry != null) {
            long daysUntilExpiry = expiry.toEpochDay() - today.toEpochDay();
            if (daysUntilExpiry <= 0) {
                score += 0.5;
                explanation.append(", +0.50 (expired or expiring today)");
            } else if (daysUntilExpiry <= 2) {
                score += 0.3;
                explanation.append(", +0.30 (expires within 2 days)");
            } else if (daysUntilExpiry <= 5) {
                score += 0.15;
                explanation.append(", +0.15 (expires within 5 days)");
            } else {
                score += 0.05;
                explanation.append(", +0.05 (expiry is more than 5 days away)");
            }
        } else {
            score += 0.1;
            explanation.append(", +0.10 (no expiry date provided)");
        }

        // Factor 2: declared food condition
        if (donation.getFoodCondition() != null) {
            switch (donation.getFoodCondition()) {
                case FRESH -> {
                    score -= 0.05;
                    explanation.append(", -0.05 (condition: FRESH)");
                }
                case GOOD -> explanation.append(", +0.00 (condition: GOOD)");
                case CONSUME_SOON -> {
                    score += 0.15;
                    explanation.append(", +0.15 (condition: CONSUME_SOON)");
                }
                case EXPIRING_TODAY -> {
                    score += 0.3;
                    explanation.append(", +0.30 (condition: EXPIRING_TODAY)");
                }
            }
        }

        // Clamp score to [0, 1]
        score = Math.max(0.0, Math.min(1.0, score));

        String label;
        if (score < 0.33) {
            label = "LOW";
        } else if (score < 0.66) {
            label = "MEDIUM";
        } else {
            label = "HIGH";
        }

        return DonationRiskPredictionResponse.builder()
                .riskScore(score)
                .riskLabel(label)
                .explanation(explanation.toString())
                .build();
    }
}

