package com.prajan.FoodReduction.DTO;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DonorResponse {

    private Long id;

    private String name;

    private String phone;

    private String address;

    private boolean active;

    private Double latitude;

    private Double longitude;

    public DonorResponse(
            Long id,
            String name,
            String phone,
            String address,
            boolean active) {

        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.active = active;
    }
}
