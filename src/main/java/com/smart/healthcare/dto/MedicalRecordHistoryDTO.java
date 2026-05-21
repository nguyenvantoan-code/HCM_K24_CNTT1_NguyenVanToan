package com.smart.healthcare.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class MedicalRecordHistoryDTO {
    private Long recordId;
    private LocalDate visitDate;
    private String doctorName;
    private String specialtyName;
    private String symptoms;
    private List<MedicineLineItemDTO> medicines;

    @Data
    public static class MedicineLineItemDTO {
        private String medicineName;
        private Integer quantity;
        private Double price;
    }
}