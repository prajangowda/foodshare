package com.prajan.FoodReduction.DTO;


import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdminAnalyticsResponse {

    private long totalDonors;
    private long totalNgos;
    private long totalVolunteers;
    private long totalDonations;
    private double foodSaved;
}