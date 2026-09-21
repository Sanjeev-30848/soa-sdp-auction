package com.klef.ms.sdp.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import com.klef.ms.sdp.dto.CreateRoomRequest;
import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.dto.UserRequest;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.service.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@Validated
@RequestMapping("/user")
@CrossOrigin("*")
public class UserController 
{
    @Autowired
    private UserService service;

    @GetMapping("/")
    public String home() 
    {
        return "User Service Project";
    }

    // Add user - Public
    @PostMapping("/add")
    public ResponseEntity<UserResponse> saveUser(
            @Valid @RequestBody UserRequest request) 
    {
        return new ResponseEntity<>(service.saveUser(request),HttpStatus.CREATED);
    }

    // Login - Public
    @PostMapping("/login")
    public ResponseEntity<UserResponse> userlogin(
            @Valid @RequestBody LoginRequest request) 
    {
        UserResponse response = service.userLogin(request);

        return ResponseEntity.ok(response);
    }

    // Display all users - JWT Required
    @GetMapping("/displayall")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<UserResponse>> getAllUsers() 
    {
        return ResponseEntity.ok(service.getAllUsers());
    }

    // Display user by id - JWT Required
    @GetMapping("/display/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) 
    {
        return ResponseEntity.ok(service.getUserById(id));
    }

    // Update user - JWT Required
    @PutMapping("/update/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id,@Valid @RequestBody UserRequest request) 
    {
        return ResponseEntity.ok(service.updateUser(id, request));
    }

    // Delete user - JWT Required
    @DeleteMapping("/delete/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) 
    {
        service.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");
    }
    
    @PostMapping("/create/room")
    	public ResponseEntity<String> createRoom(@RequestBody CreateRoomRequest cr)
    	{
    		String reponse = service.createRoom(cr);
    		return ResponseEntity.status(201).body(reponse);
    	}
    
}