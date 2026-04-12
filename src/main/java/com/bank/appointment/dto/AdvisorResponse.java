package com.bank.appointment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AdvisorResponse {
    private Long id;
    private String fullName;
    private String speciality;
    private String agencyName;
    private boolean active;
}
