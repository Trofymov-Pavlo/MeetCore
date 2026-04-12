package com.bank.appointment.dto;

import com.bank.appointment.entity.AvailabilityStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SlotResponse {
    private Long id;
    private Long advisorId;
    private String advisorName;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private AvailabilityStatus status;
}
