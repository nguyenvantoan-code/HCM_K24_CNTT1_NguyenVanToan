package com.smart.healthcare.controller;

import com.smart.healthcare.entity.Doctor;
import com.smart.healthcare.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/patient")
@RequiredArgsConstructor
public class PatientApiController {

    private final DoctorRepository doctorRepository;

    @GetMapping("/doctors-by-specialty")
    public List<Map<String, Object>> getDoctors(@RequestParam("specialtyId") Long specialtyId) {
        List<Doctor> doctors = doctorRepository.findBySpecialtyId(specialtyId);
        return doctors.stream().map(doc -> Map.<String, Object>of(
                "id", doc.getUserId(),
                "fullName", doc.getUser().getProfile() != null ? doc.getUser().getProfile().getFullName() : doc.getUser().getUsername(),
                "degree", doc.getDegree() != null ? doc.getDegree() : "Bác sĩ"
        )).collect(Collectors.toList());
    }
}