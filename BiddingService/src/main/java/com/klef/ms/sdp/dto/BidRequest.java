package com.klef.ms.sdp.dto;



import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class BidRequest {

	@NotNull(message="product id is required")
	private Long productId ;
	
	@NotNull(message="Room id is required")
	private Long roomId ;
	
	@NotNull(message="User id is required")
	private Long userId ;
	
	@NotNull(message="Amount is required")
	private Long amount ;
	
	
}
