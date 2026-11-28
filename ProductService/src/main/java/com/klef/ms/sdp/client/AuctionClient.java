package com.klef.ms.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

import com.klef.ms.sdp.dto.RoomResponse;

@FeignClient(name = "AuctionService")
public interface AuctionClient {

	 @PutMapping("/auction/{id}/open")
	    RoomResponse openRoom(@PathVariable("id") Long id);
	
}
