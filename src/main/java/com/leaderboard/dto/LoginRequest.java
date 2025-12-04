package com.leaderboard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank
    @Size(min = 3, max = 255)
    private String usernameOrEmail;

    @NotBlank
    @Size(min = 6, max = 100)
    private String password;
}


