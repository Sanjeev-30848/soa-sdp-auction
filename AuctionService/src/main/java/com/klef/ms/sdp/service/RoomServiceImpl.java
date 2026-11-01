
package com.klef.ms.sdp.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.klef.ms.sdp.client.UserClient;
import com.klef.ms.sdp.client.ProductClient;
import com.klef.ms.sdp.dto.CreateRoomRequest;
import com.klef.ms.sdp.dto.ProductResponse;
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

    @Override
    public RoomResponse createRoom(CreateRoomRequest request) {

        UserResponse user = userclient.getUserById(request.getAdminId());

        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Only an admin can create a room"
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

        Room saved = roomrepo.save(room);

        return mapToResponse(saved);
    }

    @Override
    public List<RoomResponse> displayAllRooms() {

        return roomrepo.findAll()
                .stream()
                .map(RoomServiceImpl::mapToResponse)
                .toList();
    }

    @Override
    public RoomResponse getRoomById(long id) {

        Room room = getRoom(id);

        return mapToResponse(room);
    }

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

    @Override
    @Transactional
    public RoomResponse startAuction(long id) {

        List<ProductResponse> products =
                productClient.getProductsForRoom(id);

        if (products == null || products.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Add products before starting the auction"
            );
        }

        Long firstProductId = products.stream()
                .map(ProductResponse::getId)
                .filter(Objects::nonNull)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No valid products found"
                ));

        Room room = getRoomForUpdate(id);

        if (room.getStatus() != RoomStatus.OPEN) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Room must be OPEN before starting the auction"
            );
        }

        room.setCurrentProductId(firstProductId);
        room.setStatus(RoomStatus.LIVE);

        return mapToResponse(roomrepo.save(room));
    }

    @Override
    @Transactional
    public RoomResponse pauseRoom(long id) {

        Room room = getRoomForUpdate(id);

        if (room.getStatus() != RoomStatus.LIVE) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Only a LIVE room can be paused"
            );
        }

        room.setStatus(RoomStatus.PAUSE);

        return mapToResponse(roomrepo.save(room));
    }

    @Override
    @Transactional
    public RoomResponse resumeAuction(long id) {

        Room room = getRoomForUpdate(id);

        if (room.getStatus() != RoomStatus.PAUSE) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Only a PAUSE room can be resumed"
            );
        }

        room.setStatus(RoomStatus.LIVE);

        return mapToResponse(roomrepo.save(room));
    }

    @Override
    @Transactional
    public RoomResponse endRoom(long id) {

        Room room = getRoomForUpdate(id);

        if (room.getStatus() == RoomStatus.COMPLETED
                || room.getStatus() == RoomStatus.CANCELLED) {
            return mapToResponse(room);
        }

        room.setStatus(RoomStatus.COMPLETED);
        room.setEndedAt(LocalDateTime.now());

        return mapToResponse(roomrepo.save(room));
    }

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

    private Room getRoomForUpdate(long id) {

        return roomrepo.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Room not found"
                ));
    }

    public static RoomResponse mapToResponse(Room room) {

        return RoomResponse.builder()
                .id(room.getId())
                .name(room.getName())
                .description(room.getDescription())
                .createdAt(room.getCreatedAt())
                .createdBy(room.getCreatedBy())
                .accessType(room.getAccessType().name())
                .status(room.getStatus())
                .currentProductId(room.getCurrentProductId())
                .build();
    }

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

    @Override
    public boolean roomexists(Long id) {

        return roomrepo.existsById(id);
    }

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
