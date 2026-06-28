package com.ruzekiel.contract_ai_platform.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserLoginDTO {
    @NotBlank @Email(message = "Valid email is required")
    private String email;
    @NotBlank(message = "Password is required")
    private String password;
}

