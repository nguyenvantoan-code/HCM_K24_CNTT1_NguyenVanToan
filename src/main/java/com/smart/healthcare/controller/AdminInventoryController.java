package com.smart.healthcare.controller;

import com.smart.healthcare.entity.MedicalRecord;
import com.smart.healthcare.repository.MedicalRecordRepository;
import com.smart.healthcare.service.DispensationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
@RequestMapping("/admin/inventory")
@RequiredArgsConstructor
public class AdminInventoryController {

    private final MedicalRecordRepository medicalRecordRepository;
    private final DispensationService dispensationService;

    @GetMapping("/dispense")
    public String showDispenseWorkspace(Model model) {
        List<MedicalRecord> pendingOrders = medicalRecordRepository.findAll().stream()
                .filter(r -> "PENDING".equalsIgnoreCase(r.getDispensationStatus()) && !r.getPrescriptionDetails().isEmpty())
                .toList();

        model.addAttribute("pendingOrders", pendingOrders);
        return "admin-dispense";
    }

    @PostMapping("/dispense/confirm/{id}")
    public String confirmDispensation(@PathVariable("id") Long recordId) {
        try {
            dispensationService.dispenseMedicines(recordId);
            return "redirect:/admin/inventory/dispense?success=true";
        } catch (Exception e) {
            String errorMsg = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            return "redirect:/admin/inventory/dispense?error=" + errorMsg;
        }
    }
}