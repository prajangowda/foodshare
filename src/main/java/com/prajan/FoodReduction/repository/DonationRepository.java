package com.prajan.FoodReduction.repository;

import com.prajan.FoodReduction.enums.DonationStatus;
import com.prajan.FoodReduction.model.Donation;
import com.prajan.FoodReduction.model.NGO;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface DonationRepository extends JpaRepository<Donation, Long> {
    List<Donation> findByDonorId(Long donorId);
    List<Donation> findByStatus(DonationStatus status);
    List<Donation> findByAcceptedByNgo(NGO ngo);
    List<Donation> findByAssignedVolunteerIdAndStatus(
            Long volunteerId,
            DonationStatus status
    );

    List<Donation> findByAssignedVolunteerIdAndStatusNot(
            Long volunteerId,
            DonationStatus status
    );

    @Query("SELECT d FROM Donation d WHERE d.status = com.prajan.FoodReduction.enums.DonationStatus.AVAILABLE AND (d.createdAt IS NULL OR d.createdAt > :cutoff) ORDER BY d.createdAt DESC")
    List<Donation> findActiveAvailableDonations(@Param("cutoff") LocalDateTime cutoff);

    @Transactional
    @Modifying
    @Query("UPDATE Donation d SET d.status = com.prajan.FoodReduction.enums.DonationStatus.EXPIRED WHERE d.status = com.prajan.FoodReduction.enums.DonationStatus.AVAILABLE AND d.createdAt IS NOT NULL AND d.createdAt <= :cutoff")
    int markExpiredDonations(@Param("cutoff") LocalDateTime cutoff);

    @Transactional
    @Modifying
    @Query("DELETE FROM Donation d WHERE d.donor.id = :id")
    void deleteByDonorId(Long id);
}