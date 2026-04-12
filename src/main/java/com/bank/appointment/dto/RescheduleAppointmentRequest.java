package com.bank.appointment.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RescheduleAppointmentRequest {
    @NotNull(message = "New slot ID is mandatory")
    private Long newSlotId;
}
