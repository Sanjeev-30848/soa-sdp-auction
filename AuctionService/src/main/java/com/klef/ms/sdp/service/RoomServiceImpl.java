package com.klef.ms.sdp.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.ms.sdp.dto.CreateRoomRequest;
import com.klef.ms.sdp.dto.RoomResponse;
import com.klef.ms.sdp.entity.Room;
import com.klef.ms.sdp.entity.RoomStatus;
import com.klef.ms.sdp.repository.RoomRepository;

@Service
public class RoomServiceImpl implements RoomService {
	
	@Autowired
	private RoomRepository roomrepo ;
	
	@Override
	public RoomResponse createRoom(CreateRoomRequest request) {
		Room room = Room.builder()
				.name(request.getName())
				.description(request.getDescription())
				.createdBy(request.getAdminId())
				.status(RoomStatus.DRAFT)
				.createdAt(LocalDateTime.now())
				.build(); 
		roomrepo.save(room);
		
		RoomResponse rs = mapToResponse(room);
		
		return rs ;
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
		List<Room> list = roomrepo.findAll() ;
		
		List<RoomResponse> reslist = list.stream()
				.map(room-> new RoomResponse(
					room.getId(),
					room.getName(),
					room.getDescription(),
					room.getCreatedAt() ,
					room.getCreatedBy() ,
					room.getStatus() 
					)
						)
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
	
	
	

}
