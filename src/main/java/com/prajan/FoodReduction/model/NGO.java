package com.prajan.FoodReduction.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NGO {

    @Id
    private Long id;

    @OneToOne
    @MapsId
    @JsonIgnore
    @JoinColumn(name = "id")
    private UserIn user;

    // Basic Info
    private String ngoName;
    private String contactPersonName;
    private String ngophone;
    // Location (VERY IMPORTANT for matching food)
    private String address;

    private Double latitude;
    private Double longitude;

    // Status
    private boolean isApproved; // admin approval

    @OneToMany(mappedBy = "acceptedByNgo")
    @JsonManagedReference
    private List<Donation> donations;
}
