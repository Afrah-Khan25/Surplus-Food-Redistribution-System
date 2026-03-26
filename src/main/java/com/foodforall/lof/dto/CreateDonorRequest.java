package com.foodforall.lof.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateDonorRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 200)
    private String name;

    @Size(max = 200)
    private String email;

    @Size(max = 50)
    private String phone;

    @Size(max = 500)
    private String address;

    private Double latitude;

    private Double longitude;
}
