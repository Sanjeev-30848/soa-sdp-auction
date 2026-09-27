package com.klef.ms.sdp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.klef.ms.sdp.dto.NotificationRequest;
import com.klef.ms.sdp.service.NotificationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    
    
    @GetMapping("/test")
   public ResponseEntity<String> test(){
	   
	   return ResponseEntity.ok("notication-service");
   }
    
    @PostMapping("/send")
    public ResponseEntity<String> sendNotification( @Valid @RequestBody NotificationRequest request) {

        notificationService.sendNotification(request);

        return ResponseEntity.ok(
                    "Notification sent successfully");
    }
}