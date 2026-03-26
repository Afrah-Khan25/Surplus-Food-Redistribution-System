package com.foodforall.lof.controller;

import com.foodforall.lof.dto.*;
import com.foodforall.lof.entity.Delivery;
import com.foodforall.lof.entity.Donation;
import com.foodforall.lof.repository.DeliveryRepository;
import com.foodforall.lof.repository.DonationRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/deliveries")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class DeliveryController {

    private final DeliveryRepository deliveryRepository;
    private final DonationRepository donationRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryResponse create(@Valid @RequestBody CreateDeliveryRequest req) {
        Donation donation = donationRepository.findById(req.getDonationId())
                .orElseThrow(() -> new DonationController.DonationNotFoundException(req.getDonationId()));

        Delivery d = Delivery.builder()
                .donation(donation)
                .destinationName(req.getDestinationName())
                .destinationLat(req.getDestinationLat())
                .destinationLng(req.getDestinationLng())
                .courierName(req.getCourierName())
                .currentLat(req.getInitialLat())
                .currentLng(req.getInitialLng())
                .lastLocationAt(req.getInitialLat() != null && req.getInitialLng() != null ? Instant.now() : null)
                .status(Delivery.DeliveryStatus.CREATED)
                .build();

        d = deliveryRepository.save(d);
        return toResponse(d);
    }

    @GetMapping
    public List<DeliveryResponse> list(
            @RequestParam(required = false) Delivery.DeliveryStatus status,
            @RequestParam(required = false) Long donationId
    ) {
        // Keep it simple for demo: use in-memory filtering.
        return deliveryRepository.findAll().stream()
                .filter(d -> status == null || d.getStatus() == status)
                .filter(d -> donationId == null || (d.getDonation() != null && donationId.equals(d.getDonation().getId())))
                .map(DeliveryController::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public DeliveryResponse get(@PathVariable Long id) {
        return toResponse(deliveryRepository.findById(id).orElseThrow(() -> new DeliveryNotFoundException(id)));
    }

    @GetMapping("/{id}/track")
    public DeliveryTrackResponse track(@PathVariable Long id) {
        Delivery d = deliveryRepository.findById(id).orElseThrow(() -> new DeliveryNotFoundException(id));
        return DeliveryTrackResponse.builder()
                .id(d.getId())
                .status(d.getStatus())
                .currentLat(d.getCurrentLat())
                .currentLng(d.getCurrentLng())
                .lastLocationAt(d.getLastLocationAt())
                .destinationLat(d.getDestinationLat())
                .destinationLng(d.getDestinationLng())
                .destinationName(d.getDestinationName())
                .build();
    }

    @PutMapping("/{id}/location")
    public DeliveryTrackResponse updateLocation(@PathVariable Long id, @Valid @RequestBody UpdateDeliveryLocationRequest req) {
        Delivery d = deliveryRepository.findById(id).orElseThrow(() -> new DeliveryNotFoundException(id));
        d.setCurrentLat(req.getLat());
        d.setCurrentLng(req.getLng());
        d.setLastLocationAt(Instant.now());
        if (d.getStatus() == Delivery.DeliveryStatus.CREATED || d.getStatus() == Delivery.DeliveryStatus.ASSIGNED) {
            d.setStatus(Delivery.DeliveryStatus.IN_TRANSIT);
        }
        d = deliveryRepository.save(d);
        return track(d.getId());
    }

    @PatchMapping("/{id}/assign")
    public DeliveryResponse assign(@PathVariable Long id, @Valid @RequestBody AssignDeliveryRequest req) {
        Delivery d = deliveryRepository.findById(id).orElseThrow(() -> new DeliveryNotFoundException(id));
        d.setCourierName(req.getCourierName());
        if (d.getStatus() == Delivery.DeliveryStatus.CREATED) {
            d.setStatus(Delivery.DeliveryStatus.ASSIGNED);
        }
        d = deliveryRepository.save(d);
        return toResponse(d);
    }

    @PatchMapping("/{id}/status")
    public DeliveryResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateDeliveryStatusRequest req) {
        Delivery d = deliveryRepository.findById(id).orElseThrow(() -> new DeliveryNotFoundException(id));
        d.setStatus(req.getStatus());
        if (req.getStatus() == Delivery.DeliveryStatus.DELIVERED) {
            d.setDeliveredAt(Instant.now());
        }
        d = deliveryRepository.save(d);
        return toResponse(d);
    }

    @PatchMapping("/{id}/confirm-delivered")
    public DeliveryResponse confirmDelivered(@PathVariable Long id) {
        Delivery d = deliveryRepository.findById(id).orElseThrow(() -> new DeliveryNotFoundException(id));
        d.setStatus(Delivery.DeliveryStatus.DELIVERED);
        if (d.getDeliveredAt() == null) {
            d.setDeliveredAt(Instant.now());
        }
        d = deliveryRepository.save(d);
        return toResponse(d);
    }

    private static DeliveryResponse toResponse(Delivery d) {
        return DeliveryResponse.builder()
                .id(d.getId())
                .donationId(d.getDonation() != null ? d.getDonation().getId() : null)
                .status(d.getStatus())
                .courierName(d.getCourierName())
                .destinationName(d.getDestinationName())
                .destinationLat(d.getDestinationLat())
                .destinationLng(d.getDestinationLng())
                .currentLat(d.getCurrentLat())
                .currentLng(d.getCurrentLng())
                .lastLocationAt(d.getLastLocationAt())
                .createdAt(d.getCreatedAt())
                .deliveredAt(d.getDeliveredAt())
                .build();
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    public static class DeliveryNotFoundException extends RuntimeException {
        public DeliveryNotFoundException(Long id) {
            super("Delivery not found: " + id);
        }
    }
}

