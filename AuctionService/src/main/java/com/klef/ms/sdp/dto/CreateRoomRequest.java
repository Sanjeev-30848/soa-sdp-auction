package com.klef.ms.sdp.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class CreateRoomRequest {
	
	@NotBlank(message = "Auction room name is required")
	public String name ;
	
	@NotBlank(message="Description is required")
	public String description ;
	
	@NotNull
	public Long adminId ;
	
	@NotBlank(message = "Room Privacy required")
	public String accessType ;
	

}
