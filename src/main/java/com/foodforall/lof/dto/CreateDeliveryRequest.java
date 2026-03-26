package com.foodforall.lof.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateDeliveryRequest {
    @NotNull
    private Long donationId;

    private String destinationName;
    private Double destinationLat;
    private Double destinationLng;

    private String courierName;

    private Double initialLat;
    private Double initialLng;
}

