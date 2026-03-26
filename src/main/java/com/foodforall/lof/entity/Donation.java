package com.foodforall.lof.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "donations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Donation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;

    private String quantity;  // e.g. "2 kg", "5 boxes"

    /** URL/path to food condition image (e.g. /uploads/food-1.jpg) */
    @Column(name = "image_url")
    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "food_condition")
    private FoodCondition foodCondition;

    @Column(name = "expiry_date")
    private java.time.LocalDate expiryDate;

    /** Comma-separated allergen tags, e.g. "nuts,gluten,dairy" */
    @Column(name = "allergens", length = 500)
    private String allergens;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donor_id")
    private Donor donor;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private DonationStatus status = DonationStatus.AVAILABLE;

    @Column(name = "receiver_name")
    private String receiverName;

    @Column(name = "receiver_contact")
    private String receiverContact;

    @Column(name = "reserved_at")
    private Instant reservedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public enum DonationStatus {
        AVAILABLE,
        RESERVED,
        PICKED_UP,
        CANCELLED
    }

    public enum FoodCondition {
        FRESH,
        GOOD,
        CONSUME_SOON,
        EXPIRING_TODAY
    }
}
