package com.klef.ms.sdp.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.klef.ms.sdp.entity.UserRole;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse 
{

    private Long id;
    private String name;
    private String email;
    private String contact;
    private UserRole role;
    private BigDecimal balance ;
    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String token;
}