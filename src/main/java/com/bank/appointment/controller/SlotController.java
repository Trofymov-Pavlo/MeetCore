package com.bank.appointment.controller;

import com.bank.appointment.dto.CreateSlotRequest;
import com.bank.appointment.dto.SlotResponse;
import com.bank.appointment.service.AvailabilityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/slots")
@RequiredArgsConstructor
public class SlotController {

    private final AvailabilityService availabilityService;

    @PostMapping
    @PreAuthorize("hasRole('ADVISOR')")
    public ResponseEntity<SlotResponse> createSlot(
            @Valid @RequestBody CreateSlotRequest request
    ) {
        return ResponseEntity.ok(availabilityService.createAvailability(request));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('ADVISOR')")
    public ResponseEntity<List<SlotResponse>> getMySlots() {
        return ResponseEntity.ok(availabilityService.getMyAvailabilities());
    }

    @GetMapping("/advisor/{advisorId}")
    public ResponseEntity<List<SlotResponse>> getFreeSlots(
            @PathVariable Long advisorId
    ) {
        return ResponseEntity.ok(availabilityService.getFreeAvailabilities(advisorId));
    }

    @PatchMapping("/{id}/block")
    @PreAuthorize("hasRole('ADVISOR')")
    public ResponseEntity<SlotResponse> blockSlot(@PathVariable Long id) {
        return ResponseEntity.ok(availabilityService.blockSlot(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADVISOR')")
    public ResponseEntity<Void> deleteSlot(@PathVariable Long id) {
        availabilityService.deleteAvailability(id);
        return ResponseEntity.noContent().build();
    }
}
