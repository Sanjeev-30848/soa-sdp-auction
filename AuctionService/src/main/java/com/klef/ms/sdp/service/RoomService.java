package com.klef.ms.sdp.service;


import java.util.List;

import com.klef.ms.sdp.dto.CreateRoomRequest;
import com.klef.ms.sdp.dto.RoomResponse;
import com.klef.ms.sdp.dto.UserResponse;

public interface RoomService {

//	public RoomResponse createPrivateRoom(CreateRoomRequest request);
	public RoomResponse openRoom(long id);
	public RoomResponse pauseRoom(long id);
	
	public RoomResponse createRoom(CreateRoomRequest request);
	
	public RoomResponse updateRoom(CreateRoomRequest request , Long roomId) ;

	public RoomResponse endRoom(long id);

	public List<RoomResponse> displayAllRooms();

	public RoomResponse getRoomById(long id);

	public RoomResponse resumeAuction(long id);

	public RoomResponse startAuction(long id);
	
	
	public UserResponse getUserById(Long id);
	
	public boolean roomexists(Long id);
	
	public String deleteRoom(Long id);
	
	
}

