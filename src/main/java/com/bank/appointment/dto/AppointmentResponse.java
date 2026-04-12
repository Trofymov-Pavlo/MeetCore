package com.bank.appointment.dto;

import com.bank.appointment.entity.AppointmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AppointmentResponse {
    private Long id;
    private Long slotId;
    private Long clientId;
    private String clientName;
    private Long advisorId;
    private String advisorName;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private String reason;
    private AppointmentStatus status;
}
