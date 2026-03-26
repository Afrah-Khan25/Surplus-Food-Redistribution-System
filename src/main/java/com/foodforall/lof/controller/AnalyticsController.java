package com.foodforall.lof.controller;

import com.foodforall.lof.dto.DonationRiskPredictionResponse;
import com.foodforall.lof.entity.Donation;
import com.foodforall.lof.repository.DonationRepository;
import com.foodforall.lof.service.DonationRiskModelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AnalyticsController {

    private final DonationRepository donationRepository;
    private final DonationRiskModelService donationRiskModelService;

    @GetMapping("/donations/{id}/risk")
    @ResponseStatus(HttpStatus.OK)
    public DonationRiskPredictionResponse getDonationRisk(@PathVariable Long id) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new DonationController.DonationNotFoundException(id));
        return donationRiskModelService.predict(donation);
    }
}

