package com.klef.ms.sdp.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.klef.ms.sdp.entity.UserRole;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse 
{

    private Long id;
    private String name;
    private String email;
    private String contact;
    private UserRole role;
    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String token;
}