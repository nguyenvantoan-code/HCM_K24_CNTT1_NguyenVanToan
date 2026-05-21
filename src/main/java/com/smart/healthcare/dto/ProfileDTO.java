package com.smart.healthcare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

public class ProfileDTO {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long userId;
        private String username;
        private String role;
        private String fullName;
        private String phoneNumber;
        private String email;
        private LocalDate dateOfBirth;
        private String gender;
    }

    @Data
    public static class UpdateRequest {
        private String fullName;
        private String phoneNumber;
        private String email;
        private LocalDate dateOfBirth;
        private String gender;
    }
}