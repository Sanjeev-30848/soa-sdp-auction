package com.klef.ms.sdp.service;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.ms.sdp.client.UserClient;
import com.klef.ms.sdp.client.AuctionClient;
import com.klef.ms.sdp.client.ProductClient;
import com.klef.ms.sdp.dto.AuctionRoomResponse;
import com.klef.ms.sdp.dto.ProductDetailsResponse;
import com.klef.ms.sdp.dto.BidRequest;
import com.klef.ms.sdp.dto.BidResponse;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.entity.Bid;
import com.klef.ms.sdp.entity.BidStatus;
import com.klef.ms.sdp.exception.AmountExceededException;
import com.klef.ms.sdp.repository.BidRepository;

@Service
public class BidServiceImpl implements BidService {

	@Autowired
	private BidRepository br ;
	
	@Autowired
	private UserClient userclient ;

	@Autowired
	private AuctionClient auctionClient;

	@Autowired
	private ProductClient productClient;
	
	@Override
	public String addBid(BidRequest request) {
	    if (request.getAmount() == null || request.getAmount() <= 0) {
	        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bid amount must be greater than zero");
	    }
	    AuctionRoomResponse room = auctionClient.getRoom(request.getRoomId());
	    if (room == null || !"LIVE".equalsIgnoreCase(room.getStatus())) {
	        throw new ResponseStatusException(HttpStatus.CONFLICT, "Bids are accepted only while the room is LIVE");
	    }
	    if (room.getCurrentProductId() == null || !room.getCurrentProductId().equals(request.getProductId())) {
	        throw new ResponseStatusException(HttpStatus.CONFLICT, "The bid product is not the room's current product");
	    }
	    if (room.getEndTime() == null || !room.getEndTime().isAfter(LocalDateTime.now())) {
	        throw new ResponseStatusException(HttpStatus.CONFLICT, "The current product's bidding deadline has passed");
	    }
	    ProductDetailsResponse product = productClient.getProduct(request.getProductId());
	    if (product == null || !request.getRoomId().equals(product.getRid())) {
	        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The product does not belong to this room");
	    }
	    UserResponse bidder = userclient.getCurrentUser();
	    if (bidder == null || !request.getUserId().equals(bidder.getId())) {
	        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bidder account could not be verified");
	    }
	    BigDecimal highest = br.findByProductIdOrderByAmountDescBidTimeDesc(request.getProductId())
	            .stream().filter(bid -> bid.getStatus() == BidStatus.ACCEPTED)
	            .map(bid -> BigDecimal.valueOf(bid.getAmount())).max(BigDecimal::compareTo)
	            .orElse(BigDecimal.valueOf(product.getBaseprice()));
	    if (BigDecimal.valueOf(request.getAmount()).compareTo(highest) <= 0) {
	        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bid must exceed the current highest bid");
	    }

	    Bid bid = new Bid();
	    bid.setAmount(request.getAmount());
	    bid.setProductId(request.getProductId());
	    bid.setRoomId(request.getRoomId());
	    bid.setUserId(request.getUserId());

	    if (userclient.getBalance(request.getUserId()) >= request.getAmount()) {
	        bid.setStatus(BidStatus.ACCEPTED);
	    } else {
	       throw new AmountExceededException("Bid amount Exceeded");
	    }
// exception hadling need to be added .
	    br.save(bid);
	    return "Bid added successfully";
	}

	@Override
	public Long getwinner(Long productId) {
	    List<Bid> bids = br.getAllBids(productId, "ACCEPTED");
	    if (bids.isEmpty()) {
	        throw new RuntimeException("No bids found for product: " + productId);
	    }
	    Long userId = bids.get(0).getUserId();
	    Long amount = bids.get(0).getAmount();
	    userclient.deductAmount(userId, amount);
	    return userId;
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
	            .userId(bid.getUserId())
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
