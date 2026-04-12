package com.bank.appointment.controller;

import com.bank.appointment.dto.SlotResponse;
import com.bank.appointment.service.AvailabilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final AvailabilityService availabilityService;

    @GetMapping("/slots")
    public ResponseEntity<List<SlotResponse>> searchSlots(
            @RequestParam(required = false) Long advisorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to
    ) {
        return ResponseEntity.ok(availabilityService.searchSlots(advisorId, from, to));
    }
}
