package com.bank.appointment.service;

import com.bank.appointment.dto.AdvisorResponse;
import com.bank.appointment.entity.Role;
import com.bank.appointment.entity.User;
import com.bank.appointment.exception.ResourceNotFoundException;
import com.bank.appointment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public Page<AdvisorResponse> getAdvisors(boolean isAdmin, Pageable pageable) {
        Page<User> users;
        if (isAdmin) {
            users = userRepository.findByRole(Role.ROLE_ADVISOR, pageable);
        } else {
            users = userRepository.findByRoleAndActiveTrue(Role.ROLE_ADVISOR, pageable);
        }
        return users.map(this::mapToAdvisorResponse);
    }

    public AdvisorResponse getAdvisorById(Long id) {
        return userRepository.findById(id)
                .filter(user -> user.getRole() == Role.ROLE_ADVISOR)
                .map(this::mapToAdvisorResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Advisor not found"));
    }

    private AdvisorResponse mapToAdvisorResponse(User user) {
        return AdvisorResponse.builder()
                .id(user.getId())
                .fullName(user.getFirstName() + " " + user.getLastName())
                .speciality(user.getSpeciality())
                .agencyName(user.getAgencyName())
                .active(user.isActive())
                .build();
    }
}
