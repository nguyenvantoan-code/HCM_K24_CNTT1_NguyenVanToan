package com.smart.healthcare.controller;

import com.smart.healthcare.dto.AppointmentRequestDTO;
import com.smart.healthcare.dto.ProfileDTO;
import com.smart.healthcare.entity.Appointment;
import com.smart.healthcare.entity.Doctor;
import com.smart.healthcare.entity.Role;
import com.smart.healthcare.entity.User;
import com.smart.healthcare.repository.AppointmentRepository;
import com.smart.healthcare.repository.DoctorRepository;
import com.smart.healthcare.repository.SpecialtyRepository;
import com.smart.healthcare.repository.UserRepository;
import com.smart.healthcare.service.AppointmentService;
import com.smart.healthcare.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class ViewController {

    private final UserService userService;
    private final SpecialtyRepository specialtyRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final AppointmentService appointmentService;
    @GetMapping("/login") public String loginPage() { return "login"; }
    @GetMapping("/register") public String registerPage() { return "register"; }

    @GetMapping("/")
    public String homePage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails != null) {
            ProfileDTO.Response profile = null;

            try {
                profile = userService.getProfile(userDetails.getUsername());
            } catch (Exception e) {
                profile = new ProfileDTO.Response(
                        null, userDetails.getUsername(), "ROLE_ADMIN", "Quản Trị Viên", "", "", null, ""
                );
            }

            model.addAttribute("profile", profile);

            if (profile != null && ("ADMIN".equalsIgnoreCase(profile.getRole()) || "ROLE_ADMIN".equalsIgnoreCase(profile.getRole()))) {

                model.addAttribute("totalPatients", userRepository.countByRole(Role.PATIENT));

                model.addAttribute("totalDoctors", doctorRepository.count());
                model.addAttribute("totalAppointments", appointmentRepository.countAllAppointments());
                model.addAttribute("pendingAppointments", appointmentRepository.countAppointmentsByStatus("PENDING"));
            }
        }
        return "index";
    }

    @GetMapping("/profile")
    public String profilePage(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        ProfileDTO.Response profile = userService.getProfile(userDetails.getUsername());
        model.addAttribute("profile", profile);
        return "profile";
    }

    @GetMapping("/patient/dashboard")
    public String patientDashboard(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("specialties", specialtyRepository.findAll());
        model.addAttribute("appointmentRequest", new AppointmentRequestDTO());
        if (userDetails != null) {
            var myAppointments = appointmentRepository.findAll().stream()
                    .filter(app -> app.getPatient().getUsername().equals(userDetails.getUsername())
                            && "PENDING".equalsIgnoreCase(app.getStatus()))
                    .toList();
            model.addAttribute("myAppointments", myAppointments);
        }
        return "patient-dashboard";
    }

    @PostMapping("/patient/dashboard/book")
    public String bookAppointment(@ModelAttribute("appointmentRequest") AppointmentRequestDTO requestDTO,
                                  @AuthenticationPrincipal UserDetails userDetails) {

        boolean isConflict = appointmentRepository.existsByDoctorUserIdAndAppointmentDateAndTimeSlot(
                requestDTO.getDoctorId(),
                requestDTO.getAppointmentDate(),
                requestDTO.getTimeSlot()
        );
        if (isConflict) {
            String errorMessage = URLEncoder.encode("Bác sĩ này đã có lịch hẹn vào khung giờ bạn chọn. Vui lòng đổi Khung giờ hoặc Ngày khác!", StandardCharsets.UTF_8);
            return "redirect:/patient/dashboard?error=" + errorMessage;
        }
        User currentPatient = userRepository.findByUsername(userDetails.getUsername()).orElse(null);
        Doctor targetDoctor = doctorRepository.findById(requestDTO.getDoctorId()).orElse(null);

        if (currentPatient != null && targetDoctor != null) {
            Appointment app = new Appointment();
            app.setPatient(currentPatient);
            app.setDoctor(targetDoctor);
            app.setAppointmentDate(requestDTO.getAppointmentDate());
            app.setTimeSlot(requestDTO.getTimeSlot());
            app.setStatus("PENDING");

            appointmentRepository.save(app);
        }
        return "redirect:/patient/dashboard?success=true";
    }

    @PostMapping("/patient/dashboard/cancel/{id}")
    public String cancelAppointment(@PathVariable("id") Long appointmentId,
                                    @AuthenticationPrincipal UserDetails userDetails) {
        try {
            appointmentService.cancelAppointment(appointmentId, userDetails.getUsername());
            return "redirect:/patient/dashboard?cancelSuccess=true";
        } catch (Exception e) {
            String errorMsg = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            return "redirect:/patient/dashboard?error=" + errorMsg;
        }
    }@GetMapping("/doctor/dashboard")
    public String doctorDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails != null) {
            List<Appointment> appointments = appointmentRepository.findByDoctorUserUsernameAndStatus(userDetails.getUsername(), "PENDING");
            model.addAttribute("appointments", appointments);
        }
        return "doctor-dashboard";
    }

    @PostMapping("/doctor/appointment/complete/{id}")
    public String completeAppointment(@PathVariable("id") Long id) {
        Appointment app = appointmentRepository.findById(id).orElse(null);
        if (app != null) {
            app.setStatus("COMPLETED");
            appointmentRepository.save(app);
        }
        return "redirect:/doctor/dashboard?success=true";
    }
}