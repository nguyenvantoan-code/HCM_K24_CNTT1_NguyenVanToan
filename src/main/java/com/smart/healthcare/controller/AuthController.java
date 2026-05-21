package com.smart.healthcare.controller;

import com.smart.healthcare.dto.AuthDTO;
import com.smart.healthcare.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public String register(@ModelAttribute AuthDTO.RegisterRequest request) {
        try {
            userService.register(request);
            return "redirect:/login?success=true";
        } catch (IllegalArgumentException e) {
            String errorMessage = URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
            return "redirect:/register?error=" + errorMessage;
        }
    }
}