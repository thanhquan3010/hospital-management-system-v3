package com.hospital.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityDTO {
    private Long id;
    private String name;
    private String address;
    private String contactPhone;
    private String email;
}
