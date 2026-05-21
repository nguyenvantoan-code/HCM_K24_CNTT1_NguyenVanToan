package com.smart.healthcare.entity;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum Role {
    PATIENT,
    DOCTOR,
    ADMIN;
    @JsonCreator
    public static Role fromString(String value) {
        if (value == null) return null;
        try {
            return Role.valueOf(value.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}