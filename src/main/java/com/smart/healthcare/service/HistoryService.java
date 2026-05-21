package com.smart.healthcare.service;

import com.smart.healthcare.dto.MedicalRecordHistoryDTO;
import com.smart.healthcare.entity.MedicalRecord;
import com.smart.healthcare.repository.MedicalRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HistoryService {

    private final MedicalRecordRepository medicalRecordRepository;

    public List<MedicalRecordHistoryDTO> getPatientHistory(String username) {
        List<MedicalRecord> records = medicalRecordRepository.findAll().stream()
                .filter(r -> r.getAppointment() != null &&
                        r.getAppointment().getPatient().getUsername().equals(username))
                .sorted((r1, r2) -> r2.getAppointment().getAppointmentDate().compareTo(r1.getAppointment().getAppointmentDate())) // Sắp xếp mới nhất lên đầu
                .toList();

        return records.stream().map(record -> {
            MedicalRecordHistoryDTO dto = new MedicalRecordHistoryDTO();
            dto.setRecordId(record.getId());
            dto.setVisitDate(record.getAppointment().getAppointmentDate());

            if (record.getAppointment().getDoctor() != null) {
                var doc = record.getAppointment().getDoctor();
                dto.setDoctorName(doc.getUser().getProfile() != null ? doc.getUser().getProfile().getFullName() : doc.getUser().getUsername());
                dto.setSpecialtyName(doc.getSpecialty() != null ? doc.getSpecialty().getName() : "Nội tổng quát");
            }

            dto.setSymptoms(record.getSymptoms());

            if (record.getPrescriptionDetails() != null) {
                List<MedicalRecordHistoryDTO.MedicineLineItemDTO> medDTOs = record.getPrescriptionDetails().stream().map(detail -> {
                    MedicalRecordHistoryDTO.MedicineLineItemDTO medDTO = new MedicalRecordHistoryDTO.MedicineLineItemDTO();
                    medDTO.setMedicineName(detail.getMedicine().getName());
                    medDTO.setQuantity(detail.getQuantity());
                    medDTO.setPrice(detail.getMedicine().getPrice());
                    return medDTO;
                }).collect(Collectors.toList());
                dto.setMedicines(medDTOs);
            }
            return dto;
        }).collect(Collectors.toList());
    }
}