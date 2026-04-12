package com.bank.appointment.service;

import com.bank.appointment.entity.Appointment;
import com.bank.appointment.entity.AppointmentStatus;
import com.bank.appointment.entity.NotificationLog;
import com.bank.appointment.repository.AppointmentRepository;
import com.bank.appointment.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final AppointmentRepository appointmentRepository;
    private final NotificationRepository notificationRepository;

    @Scheduled(fixedRate = 60000) // Every minute for simulation
    public void sendReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrow = now.plusDays(1);
        LocalDateTime tomorrowPlusOneHour = tomorrow.plusHours(1);

        log.info("Checking for appointments between {} and {} for reminders", tomorrow, tomorrowPlusOneHour);

        List<Appointment> appointments = appointmentRepository.findByStatusAndAvailabilityStartDateTimeBetween(
                AppointmentStatus.CONFIRMED, tomorrow, tomorrowPlusOneHour);

        for (Appointment appointment : appointments) {
            if (notificationRepository.findByAppointmentAndType(appointment, "REMINDER").isEmpty()) {
                sendReminder(appointment);
            }
        }
    }

    private void sendReminder(Appointment appointment) {
        log.info("SIMULATION: Sending reminder to {} for appointment with advisor {} at {}",
                appointment.getClient().getEmail(),
                appointment.getAvailability().getAdvisor().getLastName(),
                appointment.getAvailability().getStartDateTime());

        NotificationLog logEntry = NotificationLog.builder()
                .appointment(appointment)
                .type("REMINDER")
                .recipientEmail(appointment.getClient().getEmail())
                .status("SENT")
                .build();

        notificationRepository.save(logEntry);
    }
}
