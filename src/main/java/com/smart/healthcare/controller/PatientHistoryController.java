package com.smart.healthcare.controller;

import com.smart.healthcare.dto.MedicalRecordHistoryDTO;
import com.smart.healthcare.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientHistoryController {

    private final HistoryService historyService;

    @GetMapping("/history")
    public String showHistory(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/login";
        }


        List<MedicalRecordHistoryDTO> history = historyService.getPatientHistory(userDetails.getUsername());
        model.addAttribute("historyList", history);

        return "patient-history";
    }
}