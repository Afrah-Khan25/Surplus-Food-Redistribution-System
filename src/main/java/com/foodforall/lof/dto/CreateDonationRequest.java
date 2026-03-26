package com.foodforall.lof.dto;

import com.foodforall.lof.entity.Donation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateDonationRequest {

    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 200)
    private String title;

    @Size(max = 1000)
    private String description;

    @Size(max = 100)
    private String quantity;

    @NotNull(message = "Donor id is required")
    private Long donorId;

    private Donation.FoodCondition foodCondition;

    private LocalDate expiryDate;

    @Size(max = 500)
    private String allergens;
}
