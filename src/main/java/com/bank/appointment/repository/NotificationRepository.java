package com.bank.appointment.repository;

import com.bank.appointment.entity.Appointment;
import com.bank.appointment.entity.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotificationRepository extends JpaRepository<NotificationLog, Long> {
    Optional<NotificationLog> findByAppointmentAndType(Appointment appointment, String type);
}
