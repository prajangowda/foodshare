package com.prajan.FoodReduction.DTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VolunteerResponse {

    private Long id;

    private String name;

    private String phone;

    private String address;

    private boolean active;
}
