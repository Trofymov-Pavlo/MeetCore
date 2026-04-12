package com.bank.appointment.dto;

import com.bank.appointment.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private Role role;
    private boolean active;
    private String speciality;
    private String agencyName;
    private String meetingTypeSupported;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
