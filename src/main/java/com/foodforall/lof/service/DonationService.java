package com.foodforall.lof.service;

import com.foodforall.lof.entity.Donation;
import com.foodforall.lof.entity.Donation.DonationStatus;
import com.foodforall.lof.repository.DonationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DonationService {

    private final DonationRepository donationRepository;

    public Page<Donation> search(
            String query,
            DonationStatus status,
            Long donorId,
            LocalDate fromDate,
            LocalDate toDate,
            Double nearLat,
            Double nearLng,
            Pageable pageable
    ) {
        if (nearLat != null && nearLng != null) {
            return findNearby(nearLat, nearLng, query, status, donorId, fromDate, toDate, pageable);
        }

        Specification<Donation> spec = (root, q, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.toLowerCase() + "%";
                Predicate title = cb.like(cb.lower(root.get("title")), pattern);
                Predicate desc = cb.like(cb.lower(root.get("description")), pattern);
                Join<Donation, ?> donorJoin = root.join("donor");
                Predicate donorName = cb.like(cb.lower(donorJoin.get("name")), pattern);
                predicates.add(cb.or(title, desc, donorName));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (donorId != null) {
                predicates.add(cb.equal(root.get("donor").get("id"), donorId));
            }
            if (fromDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), fromDate.atStartOfDay(ZoneOffset.UTC).toInstant()));
            }
            if (toDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), toDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant()));
            }

            return predicates.isEmpty() ? null : cb.and(predicates.toArray(new Predicate[0]));
        };

        return donationRepository.findAll(spec, pageable);
    }

    private Page<Donation> findNearby(double lat, double lng, String query, DonationStatus status, Long donorId, LocalDate fromDate, LocalDate toDate, Pageable pageable) {
        Specification<Donation> spec = (root, q, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.isNotNull(root.get("donor").get("latitude")));
            predicates.add(cb.isNotNull(root.get("donor").get("longitude")));

            if (query != null && !query.isBlank()) {
                String pattern = "%" + query.toLowerCase() + "%";
                Predicate title = cb.like(cb.lower(root.get("title")), pattern);
                Predicate desc = cb.like(cb.lower(root.get("description")), pattern);
                Predicate donorName = cb.like(cb.lower(root.get("donor").get("name")), pattern);
                predicates.add(cb.or(title, desc, donorName));
            }
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if (donorId != null) predicates.add(cb.equal(root.get("donor").get("id"), donorId));
            if (fromDate != null) predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), fromDate.atStartOfDay(ZoneOffset.UTC).toInstant()));
            if (toDate != null) predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), toDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant()));

            return predicates.isEmpty() ? null : cb.and(predicates.toArray(new Predicate[0]));
        };

        List<Donation> all = donationRepository.findAll(spec);
        List<Donation> sorted = all.stream()
                .sorted(Comparator.comparingDouble(d -> haversineKm(lat, lng, d.getDonor().getLatitude(), d.getDonor().getLongitude())))
                .collect(Collectors.toList());

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), sorted.size());
        List<Donation> page = start >= sorted.size() ? List.of() : sorted.subList(start, end);
        return new PageImpl<>(page, pageable, sorted.size());
    }

    private static double haversineKm(double lat1, double lng1, Double lat2, Double lng2) {
        if (lat2 == null || lng2 == null) return Double.MAX_VALUE;
        double R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
