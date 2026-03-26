package com.foodforall.lof.repository;

import com.foodforall.lof.entity.Donation;
import com.foodforall.lof.entity.Donation.DonationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface DonationRepository extends JpaRepository<Donation, Long>, JpaSpecificationExecutor<Donation> {

    List<Donation> findByStatusOrderByCreatedAtDesc(DonationStatus status);

    Page<Donation> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<Donation> findByStatusOrderByCreatedAtDesc(DonationStatus status, Pageable pageable);
}
