package com.bank.appointment.repository;

import com.bank.appointment.entity.Appointment;
import com.bank.appointment.entity.AppointmentStatus;
import com.bank.appointment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByClient(User client);
    
    @Query("SELECT a FROM Appointment a WHERE a.availability.advisor = :advisor")
    List<Appointment> findByAdvisor(@Param("advisor") User advisor);

    List<Appointment> findByStatusAndAvailabilityStartDateTimeBetween(AppointmentStatus status, LocalDateTime start, LocalDateTime end);
}
