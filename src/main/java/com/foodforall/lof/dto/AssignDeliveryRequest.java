package com.foodforall.lof.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AssignDeliveryRequest {
    @NotBlank
    @Size(max = 200)
    private String courierName;
}

