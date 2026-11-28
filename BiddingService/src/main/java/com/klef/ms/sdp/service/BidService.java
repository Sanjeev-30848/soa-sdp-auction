package com.klef.ms.sdp.service;

import java.util.List;

import com.klef.ms.sdp.dto.BidRequest;
import com.klef.ms.sdp.dto.BidResponse;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.dto.WinnerResponse;

public interface BidService {
	
	public String addBid(BidRequest request );
	
	WinnerResponse getwinner(Long productId);
	
	
	List<WinnerResponse> getAllWinners(Long roomId);
	
	public List<BidResponse> getBidHistoryForProduct(Long productId); 

	public List<BidResponse> getBidHistoryInRoom(Long roomId);
	
	public UserResponse getUser(Long userid);

}
