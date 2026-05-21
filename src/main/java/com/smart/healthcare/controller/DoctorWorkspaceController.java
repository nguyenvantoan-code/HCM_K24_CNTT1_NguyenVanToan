package com.smart.healthcare.controller;

import com.smart.healthcare.dto.ExaminationRequestDTO;
import com.smart.healthcare.repository.AppointmentRepository;
import com.smart.healthcare.repository.MedicineRepository;
import com.smart.healthcare.service.ExaminationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorWorkspaceController {

    private final AppointmentRepository appointmentRepository;
    private final MedicineRepository medicineRepository;
    private final ExaminationService examinationService;

    @GetMapping("/workspace")
    public String showWorkspace(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        String currentDoctorUsername = userDetails.getUsername();

        var pendingAppointments = appointmentRepository.findAll().stream()
                .filter(app -> "PENDING".equalsIgnoreCase(app.getStatus()))
                .filter(app -> app.getDoctor() != null && app.getDoctor().getUser().getUsername().equals(currentDoctorUsername))
                .toList();

        model.addAttribute("pendingAppointments", pendingAppointments);
        model.addAttribute("availableMedicines", medicineRepository.findAll());
        model.addAttribute("examRequest", new ExaminationRequestDTO());

        return "doctor-workspace";
    }

    @PostMapping("/examination/submit")
    public String submitExamination(@ModelAttribute("examRequest") ExaminationRequestDTO dto) {
        try {
            examinationService.saveExaminationResult(dto);
            return "redirect:/doctor/workspace?success=true";
        } catch (Exception e) {
            String errorMsg = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            return "redirect:/doctor/workspace?error=" + errorMsg;
        }
    }
}