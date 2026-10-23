
package com.klef.ms.sdp.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.klef.ms.sdp.client.UserClient;
import com.klef.ms.sdp.client.ProductClient;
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
    private RoomRepository roomrepo;

    @Autowired
    private UserClient userclient;

    @Autowired
    private ProductClient productClient;

    // CREATE ROOM
    @Override
    public RoomResponse createRoom(CreateRoomRequest request) {

        UserResponse user = userclient.getUserById(request.getAdminId());

        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Only an admin can create a room"
            );
        }

        int duration = request.getDurationSeconds() != null
                ? request.getDurationSeconds()
                : 60;

        if (duration < 10 || duration > 3600) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Duration must be between 10 and 3600 seconds"
            );
        }

        Room room = new Room();

        room.setName(request.getName());
        room.setDescription(request.getDescription());
        room.setCreatedBy(user.getId());
        room.setStatus(RoomStatus.DRAFT);
        room.setCreatedAt(LocalDateTime.now());
        room.setAccessType(
            AccessType.valueOf(request.getAccessType().toUpperCase())
        );

        room.setDurationSeconds(duration);
        room.setRemainingSeconds(null);
        room.setCurrentProductId(null);
        room.setStartTime(null);
        room.setEndTime(null);

        Room saved = roomrepo.save(room);

        return mapToResponse(saved);
    }

    // DISPLAY ALL ROOMS
    @Override
    public List<RoomResponse> displayAllRooms() {

        return roomrepo.findAll()
                .stream()
                .map(RoomServiceImpl::mapToResponse)
                .toList();
    }

    // GET ROOM BY ID
    @Override
    public RoomResponse getRoomById(long id) {

        Room room = getRoom(id);

        return mapToResponse(room);
    }

    // OPEN ROOM
    @Override
    public RoomResponse openRoom(long id) {

        Room room = getRoom(id);

        if (room.getStatus() != RoomStatus.DRAFT) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Only a DRAFT room can be opened"
            );
        }

        room.setStatus(RoomStatus.OPEN);

        roomrepo.save(room);

        return mapToResponse(room);
    }

    // START AUCTION
//    @Override
//    @Transactional
//    public RoomResponse startAuction(long id) {
//
//        Room room = getRoomForUpdate(id);
//
//        if (room.getStatus() != RoomStatus.OPEN) {
//            throw new ResponseStatusException(
//                HttpStatus.CONFLICT,
//                "Room must be OPEN before starting the auction"
//            );
//        }
//
//        List<com.klef.ms.sdp.dto.ProductResponse> products =
//                productClient.getProductsForRoom(id);
//
//        if (products == null || products.isEmpty()) {
//            throw new ResponseStatusException(
//                HttpStatus.BAD_REQUEST,
//                "Add products before starting the auction"
//            );
//        }
//
//        Long firstProductId = products.stream()
//                .filter(product -> product.getId() != null)
//                .map(com.klef.ms.sdp.dto.ProductResponse::getId)
//                .min(Long::compareTo)
//                .orElseThrow(() -> new ResponseStatusException(
//                    HttpStatus.BAD_REQUEST,
//                    "No valid products found"
//                ));
//
//        LocalDateTime now = LocalDateTime.now();
//
//        room.setCurrentProductId(firstProductId);
//        room.setRemainingSeconds(room.getDurationSeconds());
//        room.setStartTime(now);
//        room.setEndTime(now.plusSeconds(room.getDurationSeconds()));
//        room.setStatus(RoomStatus.LIVE);
//
//        roomrepo.save(room);
//
//        return mapToResponse(room);
//    }

    // PAUSE AUCTION
//    @Override
//    @Transactional
//    public RoomResponse pauseRoom(long id) {
//
//        Room room = getRoomForUpdate(id);
//
//        if (room.getStatus() != RoomStatus.LIVE) {
//            throw new ResponseStatusException(
//                HttpStatus.CONFLICT,
//                "Only a LIVE room can be paused"
//            );
//        }
//
//        long remaining = room.getEndTime() == null
//                ? 0
//                : Math.max(
//                    0,
//                    Duration.between(
//                        LocalDateTime.now(),
//                        room.getEndTime()
//                    ).getSeconds()
//                );
//
//        room.setRemainingSeconds((int) remaining);
//        room.setEndTime(null);
//        room.setStatus(RoomStatus.PAUSE);
//
//        roomrepo.save(room);
//
//        return mapToResponse(room);
//    }
//
//    // RESUME AUCTION
//    @Override
//    @Transactional
//    public RoomResponse resumeAuction(long id) {
//
//        Room room = getRoomForUpdate(id);
//
//        if (room.getStatus() != RoomStatus.PAUSE) {
//            throw new ResponseStatusException(
//                HttpStatus.CONFLICT,
//                "Only a PAUSE room can be resumed"
//            );
//        }
//
//        int remaining = room.getRemainingSeconds() == null
//                ? 0
//                : room.getRemainingSeconds();
//
//        if (remaining <= 0) {
//            throw new ResponseStatusException(
//                HttpStatus.CONFLICT,
//                "No time remains to resume this product"
//            );
//        }
//
//        LocalDateTime now = LocalDateTime.now();
//
//        room.setStartTime(now);
//        room.setEndTime(now.plusSeconds(remaining));
//        room.setStatus(RoomStatus.LIVE);
//
//        roomrepo.save(room);
//
//        return mapToResponse(room);
//    }
//
//    // END ROOM
//    @Override
//    @Transactional
//    public RoomResponse endRoom(long id) {
//
//        Room room = getRoomForUpdate(id);
//
//        LocalDateTime now = LocalDateTime.now();
//
//        room.setStatus(RoomStatus.COMPLETED);
//        room.setEndedAt(now);
//        room.setEndTime(now);
//        room.setRemainingSeconds(0);
//
//        roomrepo.save(room);
//
//        return mapToResponse(room);
//    }

    // GET ROOM ENTITY
    public Room getRoom(long id) {

        Optional<Room> result = roomrepo.findById(id);

        if (result.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Room not found"
            );
        }

        return result.get();
    }

    // GET ROOM FOR UPDATE
    private Room getRoomForUpdate(long id) {

        return roomrepo.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Room not found"
                ));
    }

    // CONVERT ROOM ENTITY TO RESPONSE DTO
    public static RoomResponse mapToResponse(Room room) {

        return RoomResponse.builder()
                .id(room.getId())
                .name(room.getName())
                .description(room.getDescription())
                .createdAt(room.getCreatedAt())
                .createdBy(room.getCreatedBy())
                .accessType(room.getAccessType().name())
                .status(room.getStatus())
                .durationSeconds(room.getDurationSeconds())
                .remainingSeconds(room.getRemainingSeconds())
                .currentProductId(room.getCurrentProductId())
                .startTime(room.getStartTime())
                .endTime(room.getEndTime())
                .build();
    }

    // UPDATE ROOM
    @Override
    public RoomResponse updateRoom(
            CreateRoomRequest request,
            Long roomId) {

        Room room = getRoom(roomId);

        room.setName(request.getName());
        room.setDescription(request.getDescription());

        roomrepo.save(room);

        return mapToResponse(room);
    }

    // GET USER BY ID
    @Override
    public UserResponse getUserById(Long id) {

        UserResponse user = userclient.getUserById(id);

        if (user == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found with id: " + id
            );
        }

        return user;
    }

    // CHECK IF ROOM EXISTS
    @Override
    public boolean roomexists(Long id) {

        return roomrepo.existsById(id);
    }

    // DELETE ROOM
    @Override
    public String deleteRoom(Long id) {

        Optional<Room> result = roomrepo.findById(id);

        if (result.isEmpty()) {
            return "Room does not exist";
        }

        roomrepo.delete(result.get());

        return "Deleted successfully";
    }
}
