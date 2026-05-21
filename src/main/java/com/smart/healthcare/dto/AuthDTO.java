package com.smart.healthcare.dto;

import com.smart.healthcare.entity.Role;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class AuthDTO {
    @Data
    public static class RegisterRequest{
        private String username;
        private String password;
        private Role role;
        private String fullName;
        private String phoneNumber;
        private String email;
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate dateOfBirth;
        private String gender;

    }
    @Data
    public static class LoginRequest{
        private String username;
        private String password;
    }
}
