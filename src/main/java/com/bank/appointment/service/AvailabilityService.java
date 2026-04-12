package com.bank.appointment.service;

import com.bank.appointment.dto.CreateSlotRequest;
import com.bank.appointment.dto.SlotResponse;
import com.bank.appointment.entity.Availability;
import com.bank.appointment.entity.AvailabilityStatus;
import com.bank.appointment.entity.Role;
import com.bank.appointment.entity.User;
import com.bank.appointment.exception.BusinessException;
import com.bank.appointment.exception.OverlappingAvailabilityException;
import com.bank.appointment.exception.ResourceNotFoundException;
import com.bank.appointment.repository.AvailabilityRepository;
import com.bank.appointment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final UserRepository userRepository;

    @Transactional
    public SlotResponse createAvailability(CreateSlotRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User advisor = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (advisor.getRole() != Role.ROLE_ADVISOR) {
            throw new BusinessException("Only advisors can create availabilities");
        }

        if (request.getEndDateTime().isBefore(request.getStartDateTime())) {
            throw new BusinessException("End time must be after start time");
        }

        if (availabilityRepository.existsOverlap(advisor, request.getStartDateTime(), request.getEndDateTime())) {
            throw new OverlappingAvailabilityException("Availability overlaps with existing one");
        }

        Availability availability = Availability.builder()
                .advisor(advisor)
                .startDateTime(request.getStartDateTime())
                .endDateTime(request.getEndDateTime())
                .status(AvailabilityStatus.AVAILABLE)
                .build();

        Availability saved = availabilityRepository.save(availability);
        return mapToResponse(saved);
    }

    public List<SlotResponse> getMyAvailabilities() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User advisor = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        return availabilityRepository.findByAdvisorAndStartDateTimeAfter(advisor, LocalDateTime.now())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<SlotResponse> getFreeAvailabilities(Long advisorId) {
        return availabilityRepository.findFreeAvailabilities(advisorId, LocalDateTime.now())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<SlotResponse> searchSlots(Long advisorId, LocalDateTime from, LocalDateTime to) {
        List<Availability> availabilities;
        if (advisorId != null) {
            availabilities = availabilityRepository.findByAdvisorIdAndStatusAndStartDateTimeBetweenOrderByStartDateTimeAsc(
                    advisorId, AvailabilityStatus.AVAILABLE, from, to);
        } else {
            availabilities = availabilityRepository.findByStatusAndStartDateTimeBetweenOrderByStartDateTimeAsc(
                    AvailabilityStatus.AVAILABLE, from, to);
        }
        return availabilities.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteAvailability(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User advisor = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Availability availability = availabilityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Availability not found"));

        if (!availability.getAdvisor().getId().equals(advisor.getId())) {
            throw new BusinessException("You can only delete your own availabilities");
        }

        if (availability.getStatus() != AvailabilityStatus.AVAILABLE) {
            throw new BusinessException("Cannot delete a slot that is not AVAILABLE");
        }

        availabilityRepository.delete(availability);
    }

    @Transactional
    public SlotResponse blockSlot(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User advisor = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Availability availability = availabilityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Availability not found"));

        if (!availability.getAdvisor().getId().equals(advisor.getId())) {
            throw new BusinessException("You can only block your own availabilities");
        }

        if (availability.getStatus() != AvailabilityStatus.AVAILABLE) {
            throw new BusinessException("Only AVAILABLE slots can be blocked");
        }

        availability.setStatus(AvailabilityStatus.BLOCKED);
        return mapToResponse(availabilityRepository.save(availability));
    }

    private SlotResponse mapToResponse(Availability availability) {
        return SlotResponse.builder()
                .id(availability.getId())
                .advisorId(availability.getAdvisor().getId())
                .advisorName(availability.getAdvisor().getFirstName() + " " + availability.getAdvisor().getLastName())
                .startDateTime(availability.getStartDateTime())
                .endDateTime(availability.getEndDateTime())
                .status(availability.getStatus())
                .build();
    }
}
