package com.klef.ms.sdp.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.client.UserClient;
import com.klef.ms.sdp.dto.BidRequest;
import com.klef.ms.sdp.dto.BidResponse;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.dto.WinnerResponse;
import com.klef.ms.sdp.service.BidService;

@RestController
@RequestMapping("/bid")
public class BidController {

    @Autowired
    private BidService bidservice;
    
    @Autowired
    private UserClient userclient ;
    

    @PostMapping("/addbid")
    public ResponseEntity<String> addBid(@Valid @RequestBody BidRequest request) {

        String response = bidservice.addBid(request);
        return ResponseEntity.status(201).body(response);
    }

    	@GetMapping("/test")
    	public String test() {
    		return "Bidding service";
    	}
    	
    	// BidController.java
    	@PostMapping("/settle/{productId}")
    	public ResponseEntity<WinnerResponse> settleWinner(@PathVariable Long productId) {
    	    return ResponseEntity.ok(bidservice.getwinner(productId));
    	}

    	// Optional GET variant so the frontend can read the result without settling
    	@GetMapping("/result/{productId}")
    	public ResponseEntity<WinnerResponse> getWinner(@PathVariable Long productId) {
    	    // same method, idempotent — safe to call repeatedly
    	    return ResponseEntity.ok(bidservice.getwinner(productId));
    	}
    	
    	@GetMapping("/winners/room/{roomId}")
    	public ResponseEntity<List<WinnerResponse>> getAllWinners(@PathVariable Long roomId) {
    	    return ResponseEntity.ok(bidservice.getAllWinners(roomId));
    	}

    @GetMapping("/history/product/{productId}")
    public ResponseEntity<List<BidResponse>> getBidHistoryForProduct(
            @PathVariable Long productId) {

        List<BidResponse> history =
                bidservice.getBidHistoryForProduct(productId);

        return ResponseEntity.ok(history);
    }

    @GetMapping("/history/room/{roomId}")
    public ResponseEntity<List<BidResponse>> getBidHistoryInRoom(
            @PathVariable Long roomId) {

        List<BidResponse> history =
                bidservice.getBidHistoryInRoom(roomId);

        return ResponseEntity.ok(history);
    }
    
    public UserResponse getUser(Long id) {
    	UserResponse response = userclient.getUserById(id);
    	return response ;
    }
    
}
