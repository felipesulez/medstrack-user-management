package com.medstrack.Medstrack.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

public class LoginRequestDTO {

    @NotBlank(message = "Email cannot be blank")
    @Size(max = 255, message = "Email must be at most 255 characters")
    private String email;

    // Same upper bound as registration: longer values can never be valid and only waste CPU.
    @NotBlank(message = "Password cannot be blank")
    @Size(max = 72, message = "Password must be at most 72 characters")
    private String password;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
