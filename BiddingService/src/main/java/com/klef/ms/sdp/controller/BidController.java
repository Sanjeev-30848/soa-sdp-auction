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
    	
    @GetMapping("/winner/{productId}")
    public ResponseEntity<UserResponse> getWinner(@PathVariable Long productId) {

        Long winner = bidservice.getwinner(productId);
	    if (winner == null) return ResponseEntity.noContent().build();
        	UserResponse user = getUser(winner);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/winners/room/{roomId}")
    public ResponseEntity<List<Long>> getAllWinners(@PathVariable Long roomId) {

        List<Long> winners = bidservice.getAllWinners(roomId);

        return ResponseEntity.ok(winners);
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
