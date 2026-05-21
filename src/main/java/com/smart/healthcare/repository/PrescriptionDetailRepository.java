package com.smart.healthcare.repository;

import com.smart.healthcare.entity.PrescriptionDetail; // Đảm bảo import đúng thực thể
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PrescriptionDetailRepository extends JpaRepository<PrescriptionDetail, Long> {
}