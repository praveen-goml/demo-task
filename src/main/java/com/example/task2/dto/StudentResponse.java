package com.example.task2.dto;

public record StudentResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        Integer age,
        String grade) {
}
