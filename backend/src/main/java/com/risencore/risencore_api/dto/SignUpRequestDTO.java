package com.risencore.risencore_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SignUpRequestDTO {

    @NotBlank(message = "Username cannot be blank")
    @Size(min = 3, max = 20)
    @Pattern(
            regexp = "^[a-zA-Z0-9_.-]+$",
            message = "Username may only contain letters, numbers, dots, underscores, and hyphens")
    private String username;

    @NotBlank(message = "Password cannot be blank")
    @Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters")
    private String password;
}
