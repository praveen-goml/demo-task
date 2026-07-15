package com.example.task2.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record StudentRequest(
        @NotBlank(message = "First name is required") String firstName,
        @NotBlank(message = "Last name is required") String lastName,
        @NotBlank(message = "Email is required") @Email(message = "Email must be valid") String email,
        @Min(value = 3, message = "Age must be at least 3") @Max(value = 120, message = "Age must be realistic") Integer age,
        @NotBlank(message = "Grade is required") String grade) {
}
