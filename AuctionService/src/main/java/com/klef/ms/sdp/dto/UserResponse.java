package com.klef.ms.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
//import lombok.RequiredArgsConstructor;

@Data
@Builder
//@RequiredArgsConstructor
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse 
{

    private Long id;
    private String name;
    private String email;
    private String contact;
    private String role;
}