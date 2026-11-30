package com.prajan.FoodReduction.userservice;

import com.prajan.FoodReduction.repository.DonationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
@Slf4j
public class DonationExpirationService {

    private final DonationRepository donationRepository;

    /**
     * Periodically check and automatically expire donations older than 24 hours.
     * Runs every 5 minutes (300,000 milliseconds).
     */
    @Scheduled(fixedRate = 300000)
    @Transactional
    public void checkAndExpireDonations() {
        LocalDateTime cutoff = LocalDateTime.now(ZoneOffset.UTC).minusHours(24);
        int expiredCount = donationRepository.markExpiredDonations(cutoff);
        if (expiredCount > 0) {
            log.info("Automatic expiration task: marked {} overdue donation(s) as EXPIRED", expiredCount);
        }
    }
}
