package com.smart.healthcare.service;

import com.smart.healthcare.entity.Medicine;
import com.smart.healthcare.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.logging.Level;

@Service
@RequiredArgsConstructor
public class MedicineService {
    private final MedicineRepository medicineRepository;
    public List<Medicine> getAllMedicines(){
        return medicineRepository.findAll();
    }
    public Medicine getMedicineById(Long id){
        return medicineRepository.findById(id)
                .orElseThrow(()-> new IllegalArgumentException("Không tìm thấy loại thuốc có ID: " + id));

    }
    @Transactional
    public void saveOrUpdateMedicine(Medicine medicine){
        medicineRepository.save(medicine);
    }
    @Transactional
    public void deleteMedicine(Long id){
        if (!medicineRepository.existsById(id)){
            throw new IllegalArgumentException("Không tìm thấy thuốc để xóa ");

        }
        medicineRepository.deleteById(id);
    }
}
