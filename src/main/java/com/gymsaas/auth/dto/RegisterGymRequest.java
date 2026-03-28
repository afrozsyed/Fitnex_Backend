package com.gymsaas.auth.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterGymRequest {

    // Gym details
    @NotBlank(message = "Gym name is required")
    @Size(min = 2, max = 255, message = "Gym name must be between 2-255 characters")
    private String gymName;

    @NotBlank(message = "Gym email is required")
    @Email(message = "Invalid gym email")
    private String gymEmail;

    @NotBlank(message = "Gym phone is required")
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number")
    private String gymPhone;

    private String gymAddress;
    private String gymCity;
    private String gymState;

    // Admin user details
    @NotBlank(message = "Admin first name is required")
    private String adminFirstName;

    @NotBlank(message = "Admin last name is required")
    private String adminLastName;

    @NotBlank(message = "Admin email is required")
    @Email(message = "Invalid admin email")
    private String adminEmail;

    @NotBlank(message = "Admin password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).*$",
             message = "Password must contain uppercase, lowercase, and digit")
    private String adminPassword;

    @NotBlank(message = "Admin phone is required")
    private String adminPhone;

    // SaaS plan
    private String planId;
}
