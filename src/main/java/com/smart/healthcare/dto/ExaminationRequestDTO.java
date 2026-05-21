package com.smart.healthcare.dto;

import lombok.Data;
import java.util.List;

@Data
public class ExaminationRequestDTO {
    private Long appointmentId;
    private String symptoms;
    private List<Long> medicineIds;
    private List<Integer> quantities;
}