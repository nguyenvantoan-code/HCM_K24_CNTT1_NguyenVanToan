package com.smart.healthcare.scheduler;

import com.smart.healthcare.entity.Appointment;
import com.smart.healthcare.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AppointmentScheduler {

    private final AppointmentRepository appointmentRepository;

    @Scheduled(cron = "*/30 * * * * *")
    @Transactional
    public void autoCleanExpiredAppointments() {
        System.out.println(" [CRON JOB RUNNING] Tiến trình ngầm đang quét kiểm tra lịch hẹn quá hạn...");

        List<Appointment> pendingApps = appointmentRepository.findAll().stream()
                .filter(app -> "PENDING".equalsIgnoreCase(app.getStatus()))
                .toList();

        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        for (Appointment app : pendingApps) {
            boolean isPastDate = app.getAppointmentDate().isBefore(today);
            boolean isPastTimeToday = app.getAppointmentDate().isEqual(today)
                    && LocalTime.parse(app.getTimeSlot()).isBefore(now);

            if (isPastDate || isPastTimeToday) {
                app.setStatus("EXPIRED");
                appointmentRepository.save(app);
                System.out.println(" [TỰ ĐỘNG HỦY] Ca khám #" + app.getId() + " bị tự động hủy do quá hạn đến khám -> Giải phóng Slot!");
            }
        }
    }
}