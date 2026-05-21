package com.smart.healthcare.service;

import com.smart.healthcare.entity.MedicalRecord;
import com.smart.healthcare.entity.Medicine;
import com.smart.healthcare.entity.PrescriptionDetail;
import com.smart.healthcare.repository.MedicalRecordRepository;
import com.smart.healthcare.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DispensationService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final MedicineRepository medicineRepository;

    @Transactional(rollbackFor = Exception.class)
    public void dispenseMedicines(Long recordId) throws Exception {
        MedicalRecord record = medicalRecordRepository.findById(recordId)
                .orElseThrow(() -> new Exception("Không tìm thấy hồ sơ bệnh án mã số #" + recordId));

        if ("DISPENSED".equals(record.getDispensationStatus())) {
            throw new Exception("Đơn thuốc này đã được cấp phát trước đó rồi!");
        }

        for (PrescriptionDetail detail : record.getPrescriptionDetails()) {
            Medicine medicine = detail.getMedicine();
            if (medicine.getQuantityInStock() < detail.getQuantity()) {
                throw new Exception("Kho không đủ thuốc! " + medicine.getName() +
                        " chỉ còn tồn " + medicine.getQuantityInStock() + " viên, " +
                        "nhưng đơn yêu cầu đến " + detail.getQuantity() + " viên.");
            }
        }

        for (PrescriptionDetail detail : record.getPrescriptionDetails()) {
            Medicine medicine = detail.getMedicine();
            int newStock = medicine.getQuantityInStock() - detail.getQuantity();
            medicine.setQuantityInStock(newStock);

            medicineRepository.save(medicine);
        }

        record.setDispensationStatus("DISPENSED");
        medicalRecordRepository.save(record);
    }
}