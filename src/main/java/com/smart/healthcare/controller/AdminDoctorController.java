package com.smart.healthcare.controller;

import com.smart.healthcare.dto.DoctorRegisterDTO;
import com.smart.healthcare.repository.SpecialtyRepository;
import com.smart.healthcare.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/admin/doctors")
@RequiredArgsConstructor
public class AdminDoctorController {

    private final SpecialtyRepository specialtyRepository;
    private final UserService userService;

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("doctorDTO", new DoctorRegisterDTO());
        model.addAttribute("specialties", specialtyRepository.findAll());
        return "admin-create-doctor";
    }

    @PostMapping("/create")
    public String handleCreateDoctor(@ModelAttribute("doctorDTO") DoctorRegisterDTO dto) {
        try {
            userService.createDoctorAccount(dto);
            return "redirect:/admin/doctors/create?success=true";
        } catch (Exception e) {
            String errorMsg = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            return "redirect:/admin/doctors/create?error=" + errorMsg;
        }
    }
}