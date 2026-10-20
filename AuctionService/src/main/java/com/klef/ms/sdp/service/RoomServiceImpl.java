package com.klef.ms.sdp.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.ms.sdp.client.UserClient;
import com.klef.ms.sdp.dto.CreateRoomRequest;
import com.klef.ms.sdp.dto.RoomResponse;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.entity.AccessType;
import com.klef.ms.sdp.entity.Room;
import com.klef.ms.sdp.entity.RoomStatus;
import com.klef.ms.sdp.repository.RoomRepository;

@Service
public class RoomServiceImpl implements RoomService {
	
	@Autowired
	private RoomRepository roomrepo ;
	
	
	@Autowired
	private UserClient userclient ;
	
	
	
	@Override
	public RoomResponse createRoom(CreateRoomRequest request) {

	    UserResponse user = userclient.getUserById(request.getAdminId());

	    if (!"ADMIN".equals(user.getRole())) {
	        throw new RuntimeException("Only an admin can create a room");
	    }
	    Room room = new Room();
	    room.setName(request.getName());
	    room.setDescription(request.getDescription());
	    room.setCreatedBy(user.getId());
	    room.setStatus(RoomStatus.DRAFT);
	    room.setCreatedAt(LocalDateTime.now());
	    room.setAccessType(AccessType.valueOf(request.getAccessType().toUpperCase()));
	    Room saved = roomrepo.save(room);
	    return mapToResponse(saved);
	}

	@Override
	public RoomResponse endRoom(long id) {
		Room room = getRoom(id);
		room.setEndedAt(LocalDateTime.now());
		room.setStatus(RoomStatus.COMPLETED);
		roomrepo.save(room);
		return mapToResponse(room);
	}

	@Override
		public List<RoomResponse> displayAllRooms() {
		    List<Room> list = roomrepo.findAll();

		    List<RoomResponse> reslist = list.stream()
		        .map(room -> new RoomResponse(
		            room.getId(),
		            room.getName(),
		            room.getDescription(),
		            room.getCreatedAt(),
		            room.getCreatedBy(),
		            room.getAccessType().name(),
		            room.getStatus()
		        ))
		        .toList();

		    return reslist;
		}
	

	@Override
	public RoomResponse getRoomById(long id) {
		Room room = getRoom(id);
		return mapToResponse(room);
	}

	@Override
	public RoomResponse openRoom(long id) {
		Room room = getRoom(id);
		room.setStatus(RoomStatus.OPEN);
		roomrepo.save(room);
		return mapToResponse(room);
	}

	@Override
	public RoomResponse startAuction(long id) {
		Room room = getRoom(id);
		room.setStatus(RoomStatus.LIVE);
		roomrepo.save(room);
		return mapToResponse(room) ;
	}

	@Override
	public RoomResponse pauseRoom(long id) {
		Room room = getRoom(id);
		room.setStatus(RoomStatus.PAUSE);
		roomrepo.save(room);
		return mapToResponse(room) ;
	}

	
	public Room getRoom(long id) {
		Optional<Room> r = roomrepo.findById(id);
		if(r.isEmpty()) {
			throw new RuntimeException("room not found ") ;
		}else {
			Room room = r.get() ;
			return room;
		}
	}
	
	
	public static RoomResponse mapToResponse(Room room) {
		return RoomResponse.builder()
				.id(room.getId())
				.description(room.getDescription())
				.createdAt(room.getCreatedAt())
				.createdBy(room.getCreatedBy())
				.name(room.getName())
				.status(room.getStatus())
				.build();
	}

	@Override
	public RoomResponse updateRoom(CreateRoomRequest request , Long roomId) {
			Room room = getRoom(roomId);

		    room.setName(request.getName());
		    room.setDescription(request.getDescription());
		    room.setCreatedBy(request.getAdminId());

		    roomrepo.save(room);
		    
		return mapToResponse(room);
	}

	@Override
	public UserResponse getUserById(Long id) {

	    UserResponse user = userclient.getUserById(id);

	    if (user == null) {
	        throw new RuntimeException("User not found with id: " + id);
	    }

	    return user;
	}

	@Override
	public boolean roomexists(Long id) {
		return roomrepo.existsById(id);
		
	}


	@Override
	public String deleteRoom(Long id) {
		Optional<Room> container = roomrepo.findById(id);
		if(container.isEmpty()) {
			return "Room doesnt exists";
		}
		Room r = container.get();
		roomrepo.delete(r);
		return "deleted Successfully";
	}
	
	
	

}
