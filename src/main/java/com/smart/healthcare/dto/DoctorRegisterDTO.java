package com.smart.healthcare.dto;

import lombok.Data;

@Data
public class DoctorRegisterDTO {
    private String username;
    private String password;
    private String fullName;
    private String phoneNumber;
    private String email;
    private Long specialtyId;
    private String degree;
}