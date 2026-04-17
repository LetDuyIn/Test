package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank
    private String fullName;

    @NotBlank
    private String emailStudent;

    @NotBlank
    private String password;

    private String faculty;
    private String className;
    private String avatarUrl;
}
