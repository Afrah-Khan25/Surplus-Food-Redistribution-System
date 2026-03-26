package com.foodforall.lof.dto;

import com.foodforall.lof.entity.Delivery;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateDeliveryStatusRequest {
    @NotNull
    private Delivery.DeliveryStatus status;
}

