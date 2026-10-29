package com.klef.ms.sdp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.CreateRoomRequest;
import com.klef.ms.sdp.dto.RoomResponse;
import com.klef.ms.sdp.service.RoomService;

import jakarta.annotation.PostConstruct;

@RestController
@RequestMapping("/auction")
public class RoomController {

  @Autowired
  private RoomService rs ;
  
  @GetMapping("/test")
  public String test() {
    return "Auction service";
  }
  
  @PostMapping("/createroom")
  public ResponseEntity<RoomResponse> createRoom(@RequestBody CreateRoomRequest request) {
    RoomResponse response =  rs.createRoom(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }
  
  
   @GetMapping("/displayall")
      public ResponseEntity<List<RoomResponse>> displayAllRooms() {
     System.out.println("From suction service request recieved to display all rooms");
          List<RoomResponse> response = rs.displayAllRooms();
          return ResponseEntity.ok(response);
      }


    
      @GetMapping("/{id}")
      public ResponseEntity<RoomResponse> getRoomById(@PathVariable long id) {
          RoomResponse response = rs.getRoomById(id);
          return ResponseEntity.ok(response);
      }
  
      @PutMapping("/{id}/open")
      public ResponseEntity<RoomResponse> openRoom(@PathVariable long id) {
          RoomResponse response = rs.openRoom(id);
          return ResponseEntity.ok(response);
      }

   
      @PutMapping("/{id}/start")
      public ResponseEntity<RoomResponse> startAuction(@PathVariable long id) {
          RoomResponse response = rs.startAuction(id);
          return ResponseEntity.ok(response);
      }
  
      @PutMapping("/{id}/pause")
      public ResponseEntity<RoomResponse> pauseRoom(@PathVariable long id) {
          RoomResponse response = rs.pauseRoom(id);
          return ResponseEntity.ok(response);
      }

      @PutMapping("/{id}/resume")
      public ResponseEntity<RoomResponse> resumeRoom(@PathVariable long id) {
          return ResponseEntity.ok(rs.resumeAuction(id));
      }

      @PutMapping("/{id}/end")
      public ResponseEntity<RoomResponse> endRoom( @PathVariable long id) {
          RoomResponse response = rs.endRoom(id);
          return ResponseEntity.ok(response);
      }
      
      @PutMapping("/updateroom/{id}")
      public ResponseEntity<RoomResponse> updateRoom(@PathVariable Long id , @RequestBody CreateRoomRequest request) {
        RoomResponse response = rs.updateRoom(request, id) ;
        return ResponseEntity.status(200).body(response);
      }
      
      @GetMapping("/roomexists/{id}")
      public ResponseEntity<Boolean> roomExistsOrNot(@PathVariable Long id) {
        boolean found = rs.roomexists(id);
        return ResponseEntity.ok(found);
      }
  
      @DeleteMapping("/delete/{id}")
      public ResponseEntity<String> deleteRoom(@PathVariable Long id) {
        String response = rs.deleteRoom(id);
        return  ResponseEntity.ok(response); 
      }
      
}