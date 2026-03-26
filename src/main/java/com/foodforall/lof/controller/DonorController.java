package com.foodforall.lof.controller;

import com.foodforall.lof.dto.CreateDonorRequest;
import com.foodforall.lof.entity.Donor;
import com.foodforall.lof.repository.DonorRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donors")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DonorController {

    private final DonorRepository donorRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Donor create(@Valid @RequestBody CreateDonorRequest request) {
        Donor donor = Donor.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .build();
        return donorRepository.save(donor);
    }

    @GetMapping
    public Page<Donor> list(Pageable pageable) {
        return donorRepository.findAllByOrderByIdAsc(pageable);
    }

    @GetMapping("/{id}")
    public Donor getById(@PathVariable Long id) {
        return donorRepository.findById(id)
                .orElseThrow(() -> new DonorNotFoundException(id));
    }

    @ExceptionHandler(DonorNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(DonorNotFoundException ex) {
        return ex.getMessage();
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    public static class DonorNotFoundException extends RuntimeException {
        public DonorNotFoundException(Long id) {
            super("Donor not found: " + id);
        }
    }
}
