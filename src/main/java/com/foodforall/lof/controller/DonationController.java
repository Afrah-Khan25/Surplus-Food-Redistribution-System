package com.foodforall.lof.controller;

import com.foodforall.lof.dto.CreateDonationRequest;
import com.foodforall.lof.dto.ReserveDonationRequest;
import com.foodforall.lof.entity.Delivery;
import com.foodforall.lof.entity.Donation;
import com.foodforall.lof.entity.Donation.DonationStatus;
import com.foodforall.lof.entity.Donor;
import com.foodforall.lof.repository.DeliveryRepository;
import com.foodforall.lof.repository.DonationRepository;
import com.foodforall.lof.repository.DonorRepository;
import com.foodforall.lof.service.DonationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/donations")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DonationController {

    private final DonationRepository donationRepository;
    private final DonorRepository donorRepository;
    private final DonationService donationService;
    private final DeliveryRepository deliveryRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Donation create(@Valid @RequestBody CreateDonationRequest request) {
        if (request.getDonorId() == null) {
            throw new IllegalArgumentException("donorId is required. Create a donor first with POST /api/donors, then use that id here.");
        }
        Donor donor = donorRepository.findById(request.getDonorId())
                .orElseThrow(() -> new DonorNotFoundException(request.getDonorId()));
        Donation donation = Donation.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .quantity(request.getQuantity())
                .donor(donor)
                .status(DonationStatus.AVAILABLE)
                .foodCondition(request.getFoodCondition())
                .expiryDate(request.getExpiryDate())
                .allergens(request.getAllergens())
                .build();
        return donationRepository.save(donation);
    }

    @GetMapping
    public Page<Donation> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) DonationStatus status,
            @RequestParam(required = false) Long donorId,
            @RequestParam(required = false) LocalDate fromDate,
            @RequestParam(required = false) LocalDate toDate,
            @RequestParam(required = false) Double nearLat,
            @RequestParam(required = false) Double nearLng,
            Pageable pageable
    ) {
        return donationService.search(q, status, donorId, fromDate, toDate, nearLat, nearLng, pageable);
    }

    @GetMapping("/{id}")
    public Donation getById(@PathVariable Long id) {
        return donationRepository.findById(id)
                .orElseThrow(() -> new DonationNotFoundException(id));
    }

    @PatchMapping("/{id}/reserve")
    public Donation reserve(@PathVariable Long id, @Valid @RequestBody ReserveDonationRequest request) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new DonationNotFoundException(id));
        if (donation.getStatus() != DonationStatus.AVAILABLE) {
            throw new InvalidDonationStateException(id, donation.getStatus(), "Can only reserve donations with status AVAILABLE");
        }
        donation.setReceiverName(request.getReceiverName());
        donation.setReceiverContact(request.getReceiverContact());
        donation.setReservedAt(Instant.now());
        donation.setStatus(DonationStatus.RESERVED);
        Donation saved = donationRepository.save(donation);

        // Create (or reuse) a delivery record so the map can track progress.
        deliveryRepository.findTopByDonation_IdOrderByIdDesc(saved.getId()).orElseGet(() -> {
            Double initialLat = saved.getDonor() != null ? saved.getDonor().getLatitude() : null;
            Double initialLng = saved.getDonor() != null ? saved.getDonor().getLongitude() : null;
            Delivery d = Delivery.builder()
                    .donation(saved)
                    .destinationName(saved.getReceiverName())
                    .destinationLat(request.getReceiverLat())
                    .destinationLng(request.getReceiverLng())
                    .currentLat(initialLat)
                    .currentLng(initialLng)
                    .lastLocationAt(initialLat != null && initialLng != null ? Instant.now() : null)
                    .status(Delivery.DeliveryStatus.CREATED)
                    .build();
            return deliveryRepository.save(d);
        });

        return saved;
    }

    @PatchMapping("/{id}/pickup")
    public Donation pickup(@PathVariable Long id) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new DonationNotFoundException(id));
        if (donation.getStatus() != DonationStatus.RESERVED) {
            throw new InvalidDonationStateException(id, donation.getStatus(), "Can only mark pickup for donations with status RESERVED");
        }
        donation.setStatus(DonationStatus.PICKED_UP);
        Donation saved = donationRepository.save(donation);

        deliveryRepository.findTopByDonation_IdOrderByIdDesc(saved.getId()).ifPresent(d -> {
            if (d.getStatus() == Delivery.DeliveryStatus.CREATED || d.getStatus() == Delivery.DeliveryStatus.ASSIGNED) {
                d.setStatus(Delivery.DeliveryStatus.IN_TRANSIT);
            }
            if (d.getCurrentLat() == null && saved.getDonor() != null) d.setCurrentLat(saved.getDonor().getLatitude());
            if (d.getCurrentLng() == null && saved.getDonor() != null) d.setCurrentLng(saved.getDonor().getLongitude());
            if (d.getLastLocationAt() == null && d.getCurrentLat() != null && d.getCurrentLng() != null) {
                d.setLastLocationAt(Instant.now());
            }
            deliveryRepository.save(d);
        });

        return saved;
    }

    @PatchMapping("/{id}/cancel")
    public Donation cancel(@PathVariable Long id) {
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new DonationNotFoundException(id));
        if (donation.getStatus() != DonationStatus.AVAILABLE && donation.getStatus() != DonationStatus.RESERVED) {
            throw new InvalidDonationStateException(id, donation.getStatus(), "Can only cancel donations with status AVAILABLE or RESERVED");
        }
        donation.setStatus(DonationStatus.CANCELLED);
        return donationRepository.save(donation);
    }

    @PatchMapping("/{id}/image")
    public Donation uploadImage(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Image file is required");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("File must be an image (JPEG, PNG, GIF, WebP)");
        }
        Donation donation = donationRepository.findById(id)
                .orElseThrow(() -> new DonationNotFoundException(id));
        Path uploadDir = Paths.get(com.foodforall.lof.config.WebConfig.UPLOAD_DIR).toAbsolutePath().normalize();
        Files.createDirectories(uploadDir);
        String ext = contentType.split("/")[1].replace("jpeg", "jpg");
        String filename = "food-" + id + "-" + UUID.randomUUID().toString().substring(0, 8) + "." + ext;
        Path target = uploadDir.resolve(filename);
        file.transferTo(target.toFile());
        donation.setImageUrl("/uploads/" + filename);
        return donationRepository.save(donation);
    }

    @ExceptionHandler(DonationNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(DonationNotFoundException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(InvalidDonationStateException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleInvalidState(InvalidDonationStateException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(DonorNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleDonorNotFound(DonorNotFoundException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleBadRequest(IllegalArgumentException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(IOException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleIOException(IOException ex) {
        return "Failed to save image: " + ex.getMessage();
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    public static class DonationNotFoundException extends RuntimeException {
        public DonationNotFoundException(Long id) {
            super("Donation not found: " + id);
        }
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public static class InvalidDonationStateException extends RuntimeException {
        public InvalidDonationStateException(Long id, DonationStatus current, String message) {
            super("Donation " + id + " has status " + current + ". " + message);
        }
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    public static class DonorNotFoundException extends RuntimeException {
        public DonorNotFoundException(Long id) {
            super("Donor not found: " + id);
        }
    }
}
