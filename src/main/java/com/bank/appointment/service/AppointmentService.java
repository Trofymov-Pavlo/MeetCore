package com.bank.appointment.service;

import com.bank.appointment.dto.CreateAppointmentRequest;
import com.bank.appointment.dto.AppointmentResponse;
import com.bank.appointment.entity.*;
import com.bank.appointment.exception.AvailabilityAlreadyReservedException;
import com.bank.appointment.exception.BusinessException;
import com.bank.appointment.exception.ResourceNotFoundException;
import com.bank.appointment.repository.AppointmentRepository;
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
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final AvailabilityRepository availabilityRepository;
    private final UserRepository userRepository;

    @Transactional
    public AppointmentResponse bookAppointment(CreateAppointmentRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User client = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (client.getRole() != Role.ROLE_CLIENT) {
            throw new BusinessException("Only clients can book appointments");
        }

        Availability availability = availabilityRepository.findById(request.getSlotId())
                .orElseThrow(() -> new ResourceNotFoundException("Slot not found"));

        if (availability.getStatus() != AvailabilityStatus.AVAILABLE) {
            throw new AvailabilityAlreadyReservedException("This availability is not available");
        }

        availability.setStatus(AvailabilityStatus.BOOKED);
        availabilityRepository.save(availability);

        Appointment appointment = Appointment.builder()
                .client(client)
                .availability(availability)
                .reason(request.getReason())
                .status(AppointmentStatus.CONFIRMED)
                .build();

        Appointment saved = appointmentRepository.save(appointment);
        return mapToResponse(saved);
    }

    public List<AppointmentResponse> getMyAppointments(AppointmentStatus status, Boolean upcoming) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        List<Appointment> appointments;
        if (user.getRole() == Role.ROLE_ADVISOR) {
            appointments = appointmentRepository.findByAdvisor(user);
        } else {
            appointments = appointmentRepository.findByClient(user);
        }

        return appointments.stream()
                .filter(a -> status == null || a.getStatus() == status)
                .filter(a -> upcoming == null || (upcoming && a.getAvailability().getStartDateTime().isAfter(LocalDateTime.now())) || (!upcoming && a.getAvailability().getStartDateTime().isBefore(LocalDateTime.now())))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void cancelAppointment(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        // Check if user has permission to cancel
        boolean isClient = user.getRole() == Role.ROLE_CLIENT && appointment.getClient().getId().equals(user.getId());
        boolean isAdvisor = user.getRole() == Role.ROLE_ADVISOR && appointment.getAvailability().getAdvisor().getId().equals(user.getId());
        boolean isAdmin = user.getRole() == Role.ROLE_ADMIN;

        if (!isClient && !isAdvisor && !isAdmin) {
            throw new BusinessException("You do not have permission to cancel this appointment");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);

        Availability availability = appointment.getAvailability();
        availability.setStatus(AvailabilityStatus.AVAILABLE);
        availabilityRepository.save(availability);
    }

    @Transactional
    public AppointmentResponse rescheduleAppointment(Long id, Long newSlotId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        if (!appointment.getClient().getId().equals(user.getId())) {
            throw new BusinessException("Only the client can reschedule the appointment");
        }

        Availability oldSlot = appointment.getAvailability();
        Availability newSlot = availabilityRepository.findById(newSlotId)
                .orElseThrow(() -> new ResourceNotFoundException("New slot not found"));

        if (newSlot.getStatus() != AvailabilityStatus.AVAILABLE) {
            throw new BusinessException("New slot is not available");
        }

        // Old slot becomes AVAILABLE
        oldSlot.setStatus(AvailabilityStatus.AVAILABLE);
        availabilityRepository.save(oldSlot);

        // New slot becomes BOOKED
        newSlot.setStatus(AvailabilityStatus.BOOKED);
        availabilityRepository.save(newSlot);

        appointment.setAvailability(newSlot);
        return mapToResponse(appointmentRepository.save(appointment));
    }

    @Transactional
    public AppointmentResponse completeAppointment(Long id) {
        return updateAppointmentStatus(id, AppointmentStatus.DONE);
    }

    @Transactional
    public AppointmentResponse noShowAppointment(Long id) {
        return updateAppointmentStatus(id, AppointmentStatus.NO_SHOW);
    }

    private AppointmentResponse updateAppointmentStatus(Long id, AppointmentStatus newStatus) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));

        // Only advisor or admin
        boolean isAdvisor = appointment.getAvailability().getAdvisor().getId().equals(user.getId());
        boolean isAdmin = user.getRole() == Role.ROLE_ADMIN;

        if (!isAdvisor && !isAdmin) {
            throw new BusinessException("Only advisor or admin can change appointment status to DONE/NO_SHOW");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED) {
            throw new BusinessException("Cannot change status of a CANCELLED appointment");
        }

        appointment.setStatus(newStatus);
        return mapToResponse(appointmentRepository.save(appointment));
    }

    private AppointmentResponse mapToResponse(Appointment appointment) {
        return AppointmentResponse.builder()
                .id(appointment.getId())
                .slotId(appointment.getAvailability().getId())
                .clientId(appointment.getClient().getId())
                .clientName(appointment.getClient().getFirstName() + " " + appointment.getClient().getLastName())
                .advisorId(appointment.getAvailability().getAdvisor().getId())
                .advisorName(appointment.getAvailability().getAdvisor().getFirstName() + " " + appointment.getAvailability().getAdvisor().getLastName())
                .startDateTime(appointment.getAvailability().getStartDateTime())
                .endDateTime(appointment.getAvailability().getEndDateTime())
                .reason(appointment.getReason())
                .status(appointment.getStatus())
                .build();
    }
}
