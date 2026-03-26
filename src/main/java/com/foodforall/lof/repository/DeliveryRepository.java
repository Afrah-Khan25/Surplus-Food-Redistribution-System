package com.foodforall.lof.repository;

import com.foodforall.lof.entity.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findTopByDonation_IdOrderByIdDesc(Long donationId);
}

