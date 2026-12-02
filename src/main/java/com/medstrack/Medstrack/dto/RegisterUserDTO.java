package com.medstrack.Medstrack.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

public class RegisterUserDTO {

    @NotBlank(message = "Email cannot be blank")
    @Email(message = "Email is not valid")
    @Size(max = 255, message = "Email must be at most 255 characters")
    private String email;

    @NotBlank(message = "Name cannot be blank")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;

    // BCrypt only uses the first 72 bytes of a password.
    @NotBlank(message = "Password cannot be blank")
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    private String password;

    public String getEmail() {
        return email;
    }

    // Normalized on input so validation, lookups and storage all see the same value.
    public void setEmail(String email) {
        this.email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name == null ? null : name.trim();
    }

    public String getPassword() {
        return password;
    }

    // Never trimmed or altered: the user's exact characters are what get hashed.
    public void setPassword(String password) {
        this.password = password;
    }
}
