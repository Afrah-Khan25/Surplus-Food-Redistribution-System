package com.foodforall.lof.repository;

import com.foodforall.lof.entity.Donor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonorRepository extends JpaRepository<Donor, Long> {

    Page<Donor> findAllByOrderByIdAsc(Pageable pageable);
}
