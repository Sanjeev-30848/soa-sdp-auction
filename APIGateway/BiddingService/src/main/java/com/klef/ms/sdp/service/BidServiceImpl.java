package com.klef.ms.sdp.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.ms.sdp.dto.BidRequest;
import com.klef.ms.sdp.dto.BidResponse;
import com.klef.ms.sdp.entity.Bid;
import com.klef.ms.sdp.entity.BidStatus;
import com.klef.ms.sdp.repository.BidRepository;

@Service
public class BidServiceImpl implements BidService {

	@Autowired
	private BidRepository br ;
	
	@Override
	public String addBid(BidRequest request) {
		
		Bid bid  = new Bid();
		bid.setAmount(request.getAmount());
		bid.setProductId(request.getProductId());
		bid.setRoomId(request.getRoomId());
		bid.setUserId(request.getUserId());
//		the status has to check by the balance left in the user purse .
		bid.setStatus(BidStatus.ACCEPTED);
		
		br.save(bid); 
		return "Bid added successfully";
	}

	@Override
	public void getwinner(Long productId) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public List<Long> getAllWinners(Long roomId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<BidResponse> getBidHistoryForProduct(Long productId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<BidResponse> getBidHistoryInRoom(Long roomId) {
		// TODO Auto-generated method stub
		return null;
	}

}
