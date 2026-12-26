package com.soundspring.soundspring.dto;

import jakarta.validation.constraints.*;

public class RegistrationRequest {

    @NotBlank(message = "{validation.NotBlank}")
    @Size(min = 3, max = 50, message = "{validation.Size}")
    private String username;

    @NotBlank(message = "{validation.NotBlank}")
    @Email(message = "{validation.Email}")
    @Size(max = 150, message = "{validation.Size}")
    private String email;

    @NotBlank(message = "{validation.NotBlank}")
    @Size(min = 8, max = 72, message = "{validation.Size}")
    @Utf8Password
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}