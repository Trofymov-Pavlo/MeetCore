package com.bank.appointment.controller;

import com.bank.appointment.dto.CreateAppointmentRequest;
import com.bank.appointment.dto.AppointmentResponse;
import com.bank.appointment.dto.RescheduleAppointmentRequest;
import com.bank.appointment.entity.AppointmentStatus;
import com.bank.appointment.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    public ResponseEntity<AppointmentResponse> bookAppointment(
            @Valid @RequestBody CreateAppointmentRequest request
    ) {
        return ResponseEntity.ok(appointmentService.bookAppointment(request));
    }

    @GetMapping("/me")
    public ResponseEntity<List<AppointmentResponse>> getMyAppointments(
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false) Boolean upcoming
    ) {
        return ResponseEntity.ok(appointmentService.getMyAppointments(status, upcoming));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelAppointment(@PathVariable Long id) {
        appointmentService.cancelAppointment(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reschedule")
    public ResponseEntity<AppointmentResponse> rescheduleAppointment(
            @PathVariable Long id,
            @Valid @RequestBody RescheduleAppointmentRequest request
    ) {
        return ResponseEntity.ok(appointmentService.rescheduleAppointment(id, request.getNewSlotId()));
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<AppointmentResponse> completeAppointment(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.completeAppointment(id));
    }

    @PatchMapping("/{id}/no-show")
    public ResponseEntity<AppointmentResponse> noShowAppointment(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.noShowAppointment(id));
    }
}
