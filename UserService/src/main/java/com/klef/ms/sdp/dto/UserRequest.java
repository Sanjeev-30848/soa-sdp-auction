package com.klef.ms.sdp.dto;

import com.klef.ms.sdp.entity.UserRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Data;

@Data
public class UserRequest 
{

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email or password")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Contact is required")
    private String contact;

    @NotNull(message = "Role is required")
    private UserRole role;
    
    
    
}