package com.prajan.FoodReduction.controller;

import com.prajan.FoodReduction.DTO.*;
import com.prajan.FoodReduction.enums.DonationStatus;
import com.prajan.FoodReduction.enums.Role;
import com.prajan.FoodReduction.model.*;
import com.prajan.FoodReduction.repository.*;
import com.prajan.FoodReduction.userservice.DonationServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final DonorRepository donorRepository;
    private final NGORepository ngoRepository;
    private final VolunteerRepository volunteerRepository;
    private final DonationRepository donationRepository;
    private final UserInRepository userRepository;
    private final DonationServiceImpl donationService;


// ================= DONORS =================

@GetMapping("/donors")
public List<DonorResponse> getAllDonors() {

    List<Donor> donors = donorRepository.findAll();

    return donors.stream()
            .map(donor -> new DonorResponse(
                    donor.getId(),
                    donor.getName(),
                    donor.getPhone(),
                    donor.getAddress(),
                    donor.getUser().isActive()
            ))
            .toList();
}

// ================= NGOS =================

    @GetMapping("/ngos")
    public List<NgoResponse> getNgos() {

        List<NGO> ngos = ngoRepository.findAll();

        return ngos.stream()
                .map(ngo -> new NgoResponse(
                        ngo.getId(),
                        ngo.getNgoName(),
                        ngo.getNgophone(),
                        ngo.getAddress(),
                        ngo.getUser().isActive()
                ))
                .toList();
    }

// ================= VOLUNTEERS =================
@GetMapping("/volunteers")
public List<VolunteerResponse> getVolunteers() {

    List<Volunteer> volunteers = volunteerRepository.findAll();

    return volunteers.stream()
            .map(volunteer -> new VolunteerResponse(
                    volunteer.getId(),
                    volunteer.getName(),
                    volunteer.getPhoneNumber(),
                    volunteer.getAddress(),
                    volunteer.getUser().isActive()
            ))
            .toList();
}

// ================= DONATIONS =================

@GetMapping("/donations")
public List<DonationResponse> getAllDonations() {
    return donationService.admingetMyDonations();
}

@GetMapping("/donations/current")
public List<Donation> getCurrentDonations() {
    return donationRepository.findByStatus(DonationStatus.AVAILABLE);
}

// ================= Disable USER =================

    @PutMapping("/user/disable/{id}")
    public String disableUser(@PathVariable Long id) {

        UserIn user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setActive(false);

        userRepository.save(user);

        return "User disabled successfully";
    }

    //Enable User
    @PutMapping("/user/enable/{id}")
    public String enableUser(@PathVariable Long id) {

        UserIn user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setActive(true);

        userRepository.save(user);

        return "User enabled successfully";
    }

// ================= Donor DETAILS =================

    @GetMapping("/user/{id}")
    public AdminUserDetailsResponse getUserDetails(
            @PathVariable Long id
    ) {

        // Find user
        UserIn user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // Get donor linked to user
        Donor donor = user.getDonor();

        // Get all donations of donor
        List<Donation> donations =
                donationRepository.findByDonorId(donor.getId());

        // Build response DTO
        return AdminUserDetailsResponse.builder()

                .email(user.getEmail())

                .role(user.getRole().name())

                .phone(donor.getPhone())

                .address(donor.getAddress())

                .donationsDone(donations.size())

                .donations(donations)

                .active(donor.getUser().isActive())

                .build();
    }
// ================= ANALYTICS =================

@GetMapping("/analytics")
public AdminAnalyticsResponse getAnalytics() {



    double totalFoodSaved = donationRepository.findAll()
            .stream()
            .mapToDouble(Donation::getServesPeople)
            .sum();

    return AdminAnalyticsResponse.builder()
            .totalDonors(donorRepository.count())
            .totalNgos(ngoRepository.count())
            .totalVolunteers(volunteerRepository.count())
            .totalDonations(donationRepository.count())
            .foodSaved(totalFoodSaved)
            .build();
}

    @GetMapping("/volunteer/{id}")
    public Volunteer getVolunteer(
            @PathVariable Long id
    ) {

        return volunteerRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Volunteer not found"));
    }

    @GetMapping("/ngo/{id}")
    public NGO getNgo(
            @PathVariable Long id
    ) {

        return ngoRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("NGO not found"));
    }

}