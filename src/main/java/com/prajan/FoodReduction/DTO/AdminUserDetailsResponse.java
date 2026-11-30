package com.prajan.FoodReduction.DTO;


import com.prajan.FoodReduction.model.Donation;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserDetailsResponse {

    // User email
    private String email;

    // DONOR / NGO / VOLUNTEER
    private String role;

    // Donor phone number
    private String phone;

    // Donor address
    private String address;

    // Total donations count
    private int donationsDone;

    private boolean active;

    // Full donations list
    private List<Donation> donations;
}
