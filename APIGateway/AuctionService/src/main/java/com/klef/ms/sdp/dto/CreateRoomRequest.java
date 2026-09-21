package com.klef.ms.sdp.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor

public class CreateRoomRequest {
	
	@NotBlank(message = "Auction room name is required")
	private String name ;
	
	@NotBlank(message="Description is required")
	private String description ;
	
	@NotNull
	private Long adminId ;
	

}
