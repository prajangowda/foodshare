package com.prajan.FoodReduction.controller;


import com.prajan.FoodReduction.DTO.CreateDonationRequest;
import com.prajan.FoodReduction.DTO.DonationResponse;
import com.prajan.FoodReduction.DTO.DonorResponse;
import com.prajan.FoodReduction.model.Donor;
import com.prajan.FoodReduction.repository.DonorRepository;
import com.prajan.FoodReduction.repository.UserInRepository;
import com.prajan.FoodReduction.userservice.DonationServiceImpl;
import com.prajan.FoodReduction.userservice.SupabaseStorageService;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/donor")
public class DonorController {

    private final DonationServiceImpl donationService;
    private final DonorRepository donorRepository;
    private final UserInRepository userInRepository;
    private final SupabaseStorageService supabaseStorageService;

    public DonorController(DonationServiceImpl donationService,
                           DonorRepository donorRepository,
                           UserInRepository userInRepository,
                           SupabaseStorageService supabaseStorageService) {
        this.donationService = donationService;
        this.donorRepository = donorRepository;
        this.userInRepository = userInRepository;
        this.supabaseStorageService = supabaseStorageService;
    }

    @PostMapping(value = "/upload-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, String>> uploadFoodImage(
            @RequestParam("file") MultipartFile file
    ) {
        String imageUrl = supabaseStorageService.uploadImage(file);
        return ResponseEntity.ok(Collections.singletonMap("imageUrl", imageUrl));
    }

    @PostMapping("/donate")
    public DonationResponse createDonation(
            @RequestBody CreateDonationRequest request
    ) {
        return donationService.createDonation(request);
    }
    @GetMapping("/my")
    public List<DonationResponse> getMyDonations(
            Authentication authentication
    ) {
        return donationService.getMyDonations(
                authentication.getName()
        );
    }

    @GetMapping("/profile")
    public ResponseEntity<DonorResponse> getProfile(Authentication authentication) {

        String email = authentication.getName();

        Donor donor = userInRepository.findByEmail(email).get().getDonor();
        System.out.println("hi "+ donor);

        DonorResponse response = DonorResponse.builder()
                .id(donor.getId())
                .name(donor.getName())
                .phone(donor.getPhone())
                .address(donor.getAddress())
                .latitude(donor.getLatitude())
                .longitude(donor.getLongitude())
                .build();

        return ResponseEntity.ok(response);
    }
}
