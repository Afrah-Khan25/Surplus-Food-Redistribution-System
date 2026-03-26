package com.foodforall.lof.dto;

import com.foodforall.lof.entity.Delivery;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class DeliveryResponse {
    private Long id;
    private Long donationId;
    private Delivery.DeliveryStatus status;
    private String courierName;

    private String destinationName;
    private Double destinationLat;
    private Double destinationLng;

    private Double currentLat;
    private Double currentLng;
    private Instant lastLocationAt;

    private Instant createdAt;
    private Instant deliveredAt;
}

