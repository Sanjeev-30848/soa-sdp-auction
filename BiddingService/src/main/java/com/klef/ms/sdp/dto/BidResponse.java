package com.klef.ms.sdp.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class BidResponse {

	private Long bidID ;
	
	private Double amount;
	
	private Long productId ;
	private Long userId ;
	
	private Long roomId ;
	
	private LocalDateTime bidAt ;
	
	
}
