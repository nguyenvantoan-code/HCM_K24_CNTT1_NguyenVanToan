package com.smart.healthcare.repository;

import com.smart.healthcare.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    boolean existsByDoctorUserIdAndAppointmentDateAndTimeSlot(Long doctorId, LocalDate date, String timeSlot);
    List<Appointment> findByDoctorUserUsernameAndStatus(String username, String status);
    @Query("SELECT COUNT(a) FROM Appointment a")
    long countAllAppointments();

    @Query("SELECT COUNT(a) FROM Appointment a WHERE a.status = :status")
    long countAppointmentsByStatus(@Param("status") String status);
}