package com.foodforall.lof.dto;

import com.foodforall.lof.entity.Delivery;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class DeliveryTrackResponse {
    private Long id;
    private Delivery.DeliveryStatus status;
    private Double currentLat;
    private Double currentLng;
    private Instant lastLocationAt;
    private Double destinationLat;
    private Double destinationLng;
    private String destinationName;
}

