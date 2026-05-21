package com.smart.healthcare.service;

import com.smart.healthcare.dto.ExaminationRequestDTO;
import com.smart.healthcare.entity.*;
import com.smart.healthcare.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExaminationService {

    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordRepository medicalRecordRepository;
    private final PrescriptionDetailRepository prescriptionDetailRepository;
    private final MedicineRepository medicineRepository;

    @Transactional(rollbackFor = Exception.class)
    public void saveExaminationResult(ExaminationRequestDTO dto) {


        Appointment appointment = appointmentRepository.findById(dto.getAppointmentId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy ca khám tương ứng!"));
        appointment.setStatus("COMPLETED");
        appointmentRepository.save(appointment);

        MedicalRecord record = new MedicalRecord();
        record.setAppointment(appointment);
        record.setSymptoms(dto.getSymptoms());
        MedicalRecord savedRecord = medicalRecordRepository.save(record);

        if (dto.getMedicineIds() != null && !dto.getMedicineIds().isEmpty()) {

            for (int i = 0; i < dto.getMedicineIds().size(); i++) {
                Long medId = dto.getMedicineIds().get(i);
                Integer qty = dto.getQuantities().get(i);

                if (qty == null || qty <= 0) {
                    throw new IllegalArgumentException("Số lượng thuốc kê đơn bắt buộc phải lớn hơn 0! Hệ thống kích hoạt trạng thái Hoàn tác (Rollback).");
                }

                Medicine medicine = medicineRepository.findById(medId)
                        .orElseThrow(() -> new IllegalArgumentException("Thuốc có ID " + medId + " không tồn tại trong danh mục!"));

                PrescriptionDetail detail = new PrescriptionDetail();
                detail.setMedicalRecord(savedRecord);
                detail.setMedicine(medicine);
                detail.setQuantity(qty);
                prescriptionDetailRepository.save(detail);
            }
        }
    }
}