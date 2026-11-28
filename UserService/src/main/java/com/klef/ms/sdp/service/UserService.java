package com.klef.ms.sdp.service;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;

import com.klef.ms.sdp.dto.CreateRoomRequest;
import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.dto.RoomResponse;
import com.klef.ms.sdp.dto.UserRequest;
import com.klef.ms.sdp.dto.UserResponse;

public interface UserService {

    UserResponse saveUser(UserRequest request);

    List<UserResponse> getAllUsers();
    
    List<UserResponse> getUsers();

    UserResponse getUserById(Long id);
    UserResponse getUserByEmail(String email);
    
    Long getUserBalance(Long id);
    
    Long deductAmount(Long id , Long amount);
    
    Long SetBalance(Long id);

    UserResponse updateUser(Long id, UserRequest request);

    void deleteUser(Long id);

    UserResponse userLogin(LoginRequest request);
    
    RoomResponse createRoom(CreateRoomRequest cr);
    
    UserDetails loadUserByUsername(String username);
    
    RoomResponse updateRoom(CreateRoomRequest cr , Long id);
    
    List<RoomResponse> displayAllRooms();
    
}
