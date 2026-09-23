package com.klef.ms.sdp.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.ms.sdp.client.UserClient;
import com.klef.ms.sdp.dto.BidRequest;
import com.klef.ms.sdp.dto.BidResponse;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.entity.Bid;
import com.klef.ms.sdp.entity.BidStatus;
import com.klef.ms.sdp.repository.BidRepository;

@Service
public class BidServiceImpl implements BidService {

	@Autowired
	private BidRepository br ;
	
	@Autowired
	private UserClient userclient ;
	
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
	public Long getwinner(Long productId) {

	    List<Bid> bids = br.findByProductIdOrderByAmountDescBidTimeDesc(productId);

	    if (bids.isEmpty()) {
	        throw new RuntimeException("No bids found for product: " + productId);
	    }

	    return bids.get(0).getUserId();
	}

	@Override
	public List<Long> getAllWinners(Long roomId) {

	    List<Bid> bids = br.findByRoomIdOrderByAmountDesc(roomId);

	    if (bids.isEmpty()) {
	        return Collections.emptyList();
	    }

	    Map<Long, Bid> winners = new LinkedHashMap<>();

	    for (Bid bid : bids) {
	        winners.putIfAbsent(bid.getProductId(), bid);
	    }

	    return winners.values()
	            .stream()
	            .map(Bid::getUserId)
	            .toList();
	}

	@Override
	public List<BidResponse> getBidHistoryForProduct(Long productId) {

	    List<Bid> bids = br.findByProductIdOrderByAmountDescBidTimeDesc(productId);

	    return bids.stream()
	            .map(this::mapToResponse)
	            .toList();
	}

	@Override
	public List<BidResponse> getBidHistoryInRoom(Long roomId) {

	    List<Bid> bids = br.findByRoomIdOrderByBidTimeAsc(roomId);

	    return bids.stream()
	            .map(this::mapToResponse)
	            .toList();
	}

	private BidResponse mapToResponse(Bid bid) {

	    return BidResponse.builder()
	            .bidID(bid.getBidId())
	            .amount(bid.getAmount().doubleValue())
	            .productId(bid.getProductId())
	            .roomId(bid.getRoomId())
	            .bidAt(bid.getBidTime())
	            .build();
	}

	@Override
	public UserResponse getUser(Long userid) {
		UserResponse response = userclient.getUserById(userid);
		return response ;
	
	}

}
