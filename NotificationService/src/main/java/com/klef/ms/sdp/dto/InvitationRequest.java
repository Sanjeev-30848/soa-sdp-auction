package com.klef.ms.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvitationRequest {

	private Long rid ;
	
	private String email ; 
	
	private String notificationType ;
	
}
