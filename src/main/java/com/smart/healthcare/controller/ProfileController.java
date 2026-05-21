package com.smart.healthcare.controller;

import com.smart.healthcare.dto.ProfileDTO;
import com.smart.healthcare.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;

    @PostMapping("/update")
    public String updateMyProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @ModelAttribute ProfileDTO.UpdateRequest request) {
        userService.updateProfile(userDetails.getUsername(), request);
        return "redirect:/profile?success=true";
    }
}