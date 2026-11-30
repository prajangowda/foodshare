package com.prajan.FoodReduction.userservice;

import com.prajan.FoodReduction.DTO.DonationResponse;
import com.prajan.FoodReduction.enums.DonationStatus;
import com.prajan.FoodReduction.model.Donation;
import com.prajan.FoodReduction.model.NGO;
import com.prajan.FoodReduction.model.UserIn;
import com.prajan.FoodReduction.model.Volunteer;
import com.prajan.FoodReduction.repository.DonationRepository;
import com.prajan.FoodReduction.repository.NGORepository;
import com.prajan.FoodReduction.repository.UserInRepository;

import com.prajan.FoodReduction.repository.VolunteerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NgoService {

    private final DonationRepository donationRepository;
    private final UserInRepository userRepository;
    private final NGORepository ngoRepository;
    private final VolunteerRepository volunteerRepository;
    private final EmailService emailService;

    /* GET AVAILABLE DONATIONS */

    public List<DonationResponse> getAvailableDonations() {
        LocalDateTime cutoff = LocalDateTime.now(ZoneOffset.UTC).minusHours(24);
        List<Donation> donations = donationRepository.findActiveAvailableDonations(cutoff);

        return donations.stream()
                .map(this::mapToResponse)
                .toList();
    }

    /* ACCEPT DONATION */

    @Transactional
    public String acceptDonation(Long donationId, String email) {

        Donation donation = donationRepository.findById(donationId)
                .orElseThrow(() ->
                        new RuntimeException("Donation not found"));

        // Validate expiry
        LocalDateTime cutoff = LocalDateTime.now(ZoneOffset.UTC).minusHours(24);
        boolean isPast24Hours = donation.getCreatedAt() != null && donation.getCreatedAt().isBefore(cutoff);
        if (donation.getStatus() == DonationStatus.EXPIRED || isPast24Hours) {
            if (donation.getStatus() != DonationStatus.EXPIRED) {
                donation.setStatus(DonationStatus.EXPIRED);
                donationRepository.save(donation);
            }
            throw new RuntimeException("This donation has expired and can no longer be accepted.");
        }

        if (!donation.getStatus().equals(DonationStatus.AVAILABLE)) {
            throw new RuntimeException("Donation is not available for acceptance");
        }

        UserIn user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        NGO ngo = ngoRepository.findByUser(user)
                .orElseThrow(() ->
                        new RuntimeException("NGO not found"));

        donation.setStatus(DonationStatus.ACCEPTED);
        donation.setAcceptedByNgo(ngo);
        donation.setDeliveryAddress(ngo.getAddress());


        // FIND NEARBY VOLUNTEERS
        List<Volunteer> volunteers =
                volunteerRepository.findByAvailableTrue();

        Volunteer nearestVolunteer = null;
        double minDistance = Double.MAX_VALUE;

        for (Volunteer volunteer : volunteers) {

            double distance = DistanceUtil.calculateDistance(
                    donation.getDonor().getLatitude(),
                    donation.getDonor().getLongitude(),
                    volunteer.getLatitude(),
                    volunteer.getLongitude()
            );

            // within 6 km radius
            if (distance <= 6 && distance < minDistance) {
                minDistance = distance;
                nearestVolunteer = volunteer;
            }
        }

        if (nearestVolunteer == null) {
            return (
                    "Donation accepted by NGO. No volunteer available currently."
            );
        }
        // ASSIGN VOLUNTEER
        if (nearestVolunteer != null) {

            donation.setAssignedVolunteer(nearestVolunteer);
            donation.setAcceptedByNgo(ngo);
            emailService.sendVolunteerAssignmentEmail(
                    nearestVolunteer.getUser().getEmail(),
                    donation,
                    nearestVolunteer
            );

            nearestVolunteer.setAvailable(false);

            volunteerRepository.save(nearestVolunteer);
        }

        donationRepository.save(donation);
        return "Donation accepted successfully";
    }

    /* GET NGO ACCEPTED DONATIONS */

    public List<DonationResponse> getNgoDonations(String email) {

        UserIn user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        NGO ngo = ngoRepository.findByUser(user)
                .orElseThrow(() ->
                        new RuntimeException("NGO not found"));

        List<Donation> donations =
                donationRepository.findByAcceptedByNgo(ngo);

        return donations.stream()
                .map(this::mapToResponse)
                .toList();
    }

    /* DTO MAPPING */

    private DonationResponse mapToResponse(Donation donation) {

        String donorName = null;
        String donorPhone = null;
        if (donation.getDonor() != null) {
            donorName = donation.getDonor().getName();
            donorPhone = donation.getDonor().getPhone();
        }

        String ngoName = null;
        String ngoPhone = null;
        if (donation.getAcceptedByNgo() != null) {
            ngoName = donation.getAcceptedByNgo().getNgoName();
            ngoPhone = donation.getAcceptedByNgo().getNgophone();
        }

        String volunteerName = null;
        if (donation.getAssignedVolunteer() != null) {
            volunteerName = donation.getAssignedVolunteer().getName();
        }

        return DonationResponse.builder()
                .id(donation.getId())
                .foodType(donation.getFoodType())
                .quantity(donation.getQuantity())
                .status(donation.getStatus())
                .donorName(donorName)
                .donorPhone(donorPhone)
                .foodName(donation.getFoodName())
                .description(donation.getDescription())
                .servesPeople(donation.getServesPeople())
                .donorAddress(donation.getDonorAddress())
                .deliveryAddress(donation.getDeliveryAddress())
                .createdAt(donation.getCreatedAt())
                .expiryTime(donation.getExpiryTime())
                .imageUrl(donation.getImageUrl())
                .ngoName(ngoName)
                .ngoPhone(ngoPhone)
                .assignedVolunteerName(volunteerName)
                .build();
    }
}
