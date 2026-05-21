package com.smart.healthcare.service;

import com.smart.healthcare.entity.Appointment;
import com.smart.healthcare.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    @Transactional(rollbackFor = Exception.class)
    public void cancelAppointment(Long appointmentId, String username) throws Exception {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new Exception("Không tìm thấy lịch hẹn mã số #" + appointmentId));

        if (!appointment.getPatient().getUsername().equals(username)) {
            throw new Exception("Bạn không có quyền hủy lịch hẹn của người khác!");
        }

        if (!"PENDING".equalsIgnoreCase(appointment.getStatus())) {
            throw new Exception("Lịch hẹn này không ở trạng thái chờ khám, không thể hủy!");
        }

        LocalDate appDate = appointment.getAppointmentDate();
        LocalTime appTime = LocalTime.parse(appointment.getTimeSlot());

        LocalDateTime appointmentDateTime = LocalDateTime.of(appDate, appTime);
        LocalDateTime currentDateTime = LocalDateTime.now();

        if (currentDateTime.plusHours(24).isAfter(appointmentDateTime)) {
            throw new Exception("Quá hạn hủy lịch! Bạn chỉ được phép hủy chủ động trước giờ khám ít nhất 24 tiếng.");
        }

        appointment.setStatus("CANCELLED");
        appointmentRepository.save(appointment);
    }
}