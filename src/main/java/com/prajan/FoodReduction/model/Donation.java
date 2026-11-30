package com.prajan.FoodReduction.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.prajan.FoodReduction.enums.DonationStatus;
import com.prajan.FoodReduction.enums.FoodType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Donation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String foodName;

    private String quantity;

    private String description;

    @Column(name = "image_url", length = 1000)
    private String imageUrl;

    private LocalDateTime createdAt;

    private String donorAddress ;

    // Location where the donation is available for pickup
    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    private String deliveryAddress;

    private LocalDateTime expiryTime;

    private Integer servesPeople;

    @Enumerated(EnumType.STRING)
    private FoodType foodType;

    @Enumerated(EnumType.STRING)
    private DonationStatus status;

    @ManyToOne
    @JoinColumn(name = "donor_id")
    private Donor donor;

    @ManyToOne
    @JsonBackReference
    private NGO acceptedByNgo;

    @ManyToOne
    @JoinColumn(name = "volunteer_id")
    @JsonBackReference
    private Volunteer assignedVolunteer;
}