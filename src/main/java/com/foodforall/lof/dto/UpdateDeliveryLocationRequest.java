package com.foodforall.lof.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateDeliveryLocationRequest {
    @NotNull
    private Double lat;
    @NotNull
    private Double lng;
}

