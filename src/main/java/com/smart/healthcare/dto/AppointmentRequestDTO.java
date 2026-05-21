package com.smart.healthcare.dto;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRequestDTO {
    private Long doctorId;
    private LocalDate appointmentDate;
    private String timeSlot;
}