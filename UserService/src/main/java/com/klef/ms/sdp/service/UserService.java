package com.klef.ms.sdp.service;

import java.util.List;

import com.klef.ms.sdp.dto.CreateRoomRequest;
import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.dto.UserRequest;
import com.klef.ms.sdp.dto.UserResponse;

public interface UserService {

    UserResponse saveUser(UserRequest request);

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long id);

    UserResponse updateUser(Long id, UserRequest request);

    void deleteUser(Long id);

    UserResponse userLogin(LoginRequest request);
    
    String createRoom(CreateRoomRequest cr);
}