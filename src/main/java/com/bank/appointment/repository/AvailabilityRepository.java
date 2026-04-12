package com.bank.appointment.repository;

import com.bank.appointment.entity.Availability;
import com.bank.appointment.entity.AvailabilityStatus;
import com.bank.appointment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AvailabilityRepository extends JpaRepository<Availability, Long> {
    List<Availability> findByAdvisorAndStartDateTimeAfter(User advisor, LocalDateTime now);
    
    @Query("SELECT a FROM Availability a WHERE a.advisor.id = :advisorId AND a.status = 'AVAILABLE' AND a.startDateTime >= :now")
    List<Availability> findFreeAvailabilities(@Param("advisorId") Long advisorId, @Param("now") LocalDateTime now);
    
    @Query("SELECT COUNT(a) > 0 FROM Availability a WHERE a.advisor = :advisor AND (" +
           "(:start BETWEEN a.startDateTime AND a.endDateTime) OR " +
           "(:end BETWEEN a.startDateTime AND a.endDateTime) OR " +
           "(a.startDateTime BETWEEN :start AND :end))")
    boolean existsOverlap(@Param("advisor") User advisor, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    List<Availability> findByStatusAndStartDateTimeBetweenOrderByStartDateTimeAsc(AvailabilityStatus status, LocalDateTime from, LocalDateTime to);
    
    List<Availability> findByAdvisorIdAndStatusAndStartDateTimeBetweenOrderByStartDateTimeAsc(Long advisorId, AvailabilityStatus status, LocalDateTime from, LocalDateTime to);
}
