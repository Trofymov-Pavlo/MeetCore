package com.bank.appointment.controller;

import com.bank.appointment.dto.AdvisorResponse;
import com.bank.appointment.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/advisors")
@RequiredArgsConstructor
public class AdvisorController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<Page<AdvisorResponse>> getAdvisors(Authentication authentication, Pageable pageable) {
        boolean isAdmin = authentication != null && authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        return ResponseEntity.ok(userService.getAdvisors(isAdmin, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdvisorResponse> getAdvisor(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getAdvisorById(id));
    }

}
