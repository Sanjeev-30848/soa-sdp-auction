package com.klef.ms.sdp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.BidRequest;
import com.klef.ms.sdp.service.BidService;

@RestController
@RequestMapping("/bid")
public class BidController {
	
	@Autowired
	public BidService bidservice ; 
	
	@PostMapping("/addbid")
	public ResponseEntity<String> addBid(@RequestBody BidRequest request) {
		
		String response = bidservice.addBid(request);
		return ResponseEntity.status(201).body(response);
	}
}
