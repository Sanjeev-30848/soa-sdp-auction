package com.klef.ms.sdp.client;

import java.util.List;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.klef.ms.sdp.configuration.FeignConfig;
import com.klef.ms.sdp.dto.CreateRoomRequest;
import com.klef.ms.sdp.dto.RoomResponse;

import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "AuctionService",
			configuration = FeignConfig.class )
public interface AuctionClient 
{
	@PostMapping("/auction/createroom")
	RoomResponse createRoom(@RequestBody CreateRoomRequest cr);
	
	
	@PostMapping("/auction/updateroom/{id}")
	RoomResponse updateRoom(@RequestBody CreateRoomRequest cr , @PathVariable Long id);
	
	@GetMapping("/auction/displayall")
	List<RoomResponse> displayAllRooms();
	
}
