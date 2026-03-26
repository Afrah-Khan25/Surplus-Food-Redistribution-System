package com.foodforall.lof.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReserveDonationRequest {

    @NotBlank(message = "Receiver name is required")
    @Size(max = 200)
    private String receiverName;

    @Size(max = 200)
    private String receiverContact;

    /**
     * Optional location of the receiver/NGO so we can track deliveries on a map.
     * If omitted, delivery can still be created but without a destination marker.
     */
    private Double receiverLat;
    private Double receiverLng;
}
