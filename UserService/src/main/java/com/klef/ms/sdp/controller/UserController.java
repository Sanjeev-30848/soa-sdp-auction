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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.http.ResponseEntity;

import com.klef.ms.sdp.dto.CreateRoomRequest;
import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.dto.RoomResponse;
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
    
    @GetMapping("/test")
    public String Test()
    {
    	return "User service is running";
    }

    // Add user - Public
    @PostMapping("/add")
    public ResponseEntity<UserResponse> saveUser( @Valid @RequestBody UserRequest request) 
    {
    	System.out.println("Request recieved to create user");
        return new ResponseEntity<>(service.saveUser(request),HttpStatus.CREATED);
    }

    // Login - Public
    @PostMapping("/login")
    public ResponseEntity<UserResponse> userlogin(@Valid @RequestBody LoginRequest request) 
    {
    	System.out.println("Request recieved to login");
        UserResponse response = service.userLogin(request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(@AuthenticationPrincipal UserDetails principal) {
        return ResponseEntity.ok(service.getUserByEmail(principal.getUsername()));
    }

    // Display all users - JWT Required
    @GetMapping("/displayall")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<UserResponse>> getAllUsers() 
    {
    	System.out.println("Request recieved to display all user");
        return ResponseEntity.ok(service.getAllUsers());
    }

    // Display user by id - JWT Required
    @GetMapping("/display/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) 
    {
    	System.out.println("Request recieved to get user by id ");
        return ResponseEntity.ok(service.getUserById(id));
    }

    // Update user - JWT Required
    @PutMapping("/update/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id,@Valid @RequestBody UserRequest request) 
    {
    	System.out.println("Request recieved to update user ");
        return ResponseEntity.ok(service.updateUser(id, request));
    }

    // Delete user - JWT Required
    @DeleteMapping("/delete/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) 
    {
    	System.out.println("Request recieved to delete user");
        service.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");
    }
    
    @PostMapping("/create/room")
<<<<<<< HEAD
    public ResponseEntity<RoomResponse> createRoom(@RequestBody CreateRoomRequest cr)
    {
=======
    public ResponseEntity<?> createRoom(
            @RequestBody CreateRoomRequest cr) {

>>>>>>> 36248d3df41cf2df98514e05e15502fe4efdf8f7
        System.out.println("Request received to create room");

        RoomResponse response = service.createRoom(cr);
        if(response!=null) {

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }else {
        	return ResponseEntity.status(503).body("Auction service unavailable");
        }
    }
    
    @PostMapping("/updateroom/{id}")
    public ResponseEntity<RoomResponse> updateRoom(@RequestBody CreateRoomRequest cr, @PathVariable Long id) {

        System.out.println("Request received to update room");

        RoomResponse response = service.updateRoom(cr, id);

        return ResponseEntity.ok(response);
    }
<<<<<<< HEAD
  
   
=======
    
    @GetMapping("/getusers")
    public ResponseEntity<List<UserResponse>> getUsers() {
    	List<UserResponse> response = service.getUsers();
    	return ResponseEntity.ok(response);
    }
    
>>>>>>> 36248d3df41cf2df98514e05e15502fe4efdf8f7
    @GetMapping("/displayallrooms")

    public ResponseEntity<List<RoomResponse>> displayAllRooms() {

    	System.out.println("Request recieved to display rooms");
    	return ResponseEntity.status(200).body(service.displayAllRooms());
    }
    
    @GetMapping("/getbalance/{id}")
    public ResponseEntity<Long> getUserBalance(@PathVariable Long id) {
        Long balance =service.getUserBalance(id);
        return ResponseEntity.ok(balance);
    }

    @PutMapping("/deduct/{id}/{amount}")
    public ResponseEntity<Long> deductAmount(
            @PathVariable Long id,
            @PathVariable Long amount) {

     Long new_balance	= service.deductAmount(id, amount);
        return ResponseEntity.ok(new_balance);
    }
    
    
}
