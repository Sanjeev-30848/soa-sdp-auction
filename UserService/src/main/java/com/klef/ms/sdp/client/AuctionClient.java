package com.klef.ms.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

import com.klef.ms.sdp.configuration.FeignConfig;
import com.klef.ms.sdp.dto.CreateRoomRequest;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

@FeignClient(name = "AuctionService",
			configuration = FeignConfig.class )
public interface AuctionClient 
{
	@PostMapping("/auction/createroom")
	
		String createRoom(@RequestBody CreateRoomRequest cr);
	
}
