
package com.klef.ms.sdp.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.klef.ms.sdp.client.AuctionClient;
import com.klef.ms.sdp.client.ProductClient;
import com.klef.ms.sdp.client.UserClient;
import com.klef.ms.sdp.dto.AuctionRoomResponse;
import com.klef.ms.sdp.dto.BidRequest;
import com.klef.ms.sdp.dto.BidResponse;
import com.klef.ms.sdp.dto.ProductDetailsResponse;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.dto.WinnerResponse;
import com.klef.ms.sdp.entity.Bid;
import com.klef.ms.sdp.entity.BidStatus;
import com.klef.ms.sdp.exception.AmountExceededException;
import com.klef.ms.sdp.repository.BidRepository;

@Service
public class BidServiceImpl implements BidService {

    @Autowired
    private BidRepository br;

    @Autowired
    private UserClient userclient;

    @Autowired
    private AuctionClient auctionClient;

    @Autowired
    private ProductClient productClient;

    @Override
    public String addBid(BidRequest request) {
        validateBidAmount(request);

        AuctionRoomResponse room = auctionClient.getRoom(request.getRoomId());
        validateRoom(room, request);

        ProductDetailsResponse product =
                productClient.getProduct(request.getProductId());
        validateProduct(product, request);

        UserResponse bidder = userclient.getCurrentUser();
        validateBidder(bidder, request);

        BigDecimal highestBid = getHighestAcceptedBid(product);

        BigDecimal requestedAmount =
                BigDecimal.valueOf(request.getAmount());

        if (requestedAmount.compareTo(highestBid) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Bid must exceed the current highest bid"
            );
        }

        if (userclient.getBalance(request.getUserId())
                < request.getAmount()) {
            throw new AmountExceededException("Bid amount exceeded");
        }

        Bid bid = new Bid();
        bid.setAmount(request.getAmount());
        bid.setProductId(request.getProductId());
        bid.setRoomId(request.getRoomId());
        bid.setUserId(request.getUserId());
        bid.setStatus(BidStatus.ACCEPTED);

        br.save(bid);

        return "Bid added successfully";
    }

    private void validateBidAmount(BidRequest request) {
        if (request.getAmount() == null || request.getAmount() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Bid amount must be greater than zero"
            );
        }
    }

    private void validateRoom(
            AuctionRoomResponse room, BidRequest request) {

        if (room == null || !"LIVE".equalsIgnoreCase(room.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bids are accepted only while the room is LIVE"
            );
        }

        if (room.getCurrentProductId() == null
                || !room.getCurrentProductId()
                        .equals(request.getProductId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "The bid product is not the room's current product"
            );
        }

        if (room.getEndTime() == null
                || !room.getEndTime().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "The current product's bidding deadline has passed"
            );
        }
    }

    private void validateProduct(
            ProductDetailsResponse product, BidRequest request) {

        if (product == null
                || !request.getRoomId().equals(product.getRid())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "The product does not belong to this room"
            );
        }
    }

    private void validateBidder(
            UserResponse bidder, BidRequest request) {

        if (bidder == null
                || !request.getUserId().equals(bidder.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Bidder account could not be verified"
            );
        }
    }

    private BigDecimal getHighestAcceptedBid(
            ProductDetailsResponse product) {

        return br.findByProductIdOrderByAmountDescBidTimeDesc(
                        product.getId())
                .stream()
                .filter(bid -> bid.getStatus() == BidStatus.ACCEPTED)
                .map(bid -> BigDecimal.valueOf(bid.getAmount()))
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.valueOf(product.getBaseprice()));
    }

 // BidServiceImpl.java — replace the existing getwinner

    @Override
    public WinnerResponse getwinner(Long productId) {

        List<Bid> accepted = br.getAllBids(
                productId, String.valueOf(BidStatus.ACCEPTED));

        // Already settled? Return the recorded winner without re-deducting.
        List<Bid> won = br.getAllBids(
                productId, String.valueOf(BidStatus.WON));
        if (!won.isEmpty()) {
            Bid w = won.get(0);
            return WinnerResponse.builder()
                    .productId(productId)
                    .winnerUserId(w.getUserId())
                    .finalAmount(w.getAmount())
                    .status("WON")
                    .build();
        }

        if (accepted.isEmpty()) {
            return WinnerResponse.builder()
                    .productId(productId)
                    .status("UNSOLD")
                    .build();
        }

        // Highest accepted bid wins.
        Bid winningBid = accepted.stream()
                .max(java.util.Comparator.comparing(Bid::getAmount))
                .orElseThrow();

        // Deduct balance.
        userclient.deductAmount(
                winningBid.getUserId(),
                winningBid.getAmount()
        );

        // Mark the bid settled (idempotency marker; no new table).
        winningBid.setStatus(BidStatus.WON);
        br.save(winningBid);

        return WinnerResponse.builder()
                .productId(productId)
                .winnerUserId(winningBid.getUserId())
                .finalAmount(winningBid.getAmount())
                .status("WON")
                .build();
    }

 
    @Override
    public List<WinnerResponse> getAllWinners(Long roomId) {
        List<Bid> bids = br.findByRoomIdOrderByAmountDesc(roomId);
        if (bids.isEmpty()) return java.util.Collections.emptyList();

        java.util.Map<Long, Bid> topPerProduct = new java.util.LinkedHashMap<>();
        for (Bid bid : bids) {
            if (bid.getStatus() == BidStatus.ACCEPTED
                    || bid.getStatus() == BidStatus.WON) {
                topPerProduct.putIfAbsent(bid.getProductId(), bid);
            }
        }

        return topPerProduct.values().stream()
                .map(b -> WinnerResponse.builder()
                        .productId(b.getProductId())
                        .winnerUserId(b.getUserId())
                        .finalAmount(b.getAmount())
                        .status(b.getStatus() == BidStatus.WON ? "WON" : "PENDING")
                        .build())
                .toList();
    }
    @Override
    public List<BidResponse> getBidHistoryForProduct(Long productId) {
        return br.findByProductIdOrderByAmountDescBidTimeDesc(productId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<BidResponse> getBidHistoryInRoom(Long roomId) {
        return br.findByRoomIdOrderByBidTimeAsc(roomId)
                .stream()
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
        return userclient.getUserById(userid);
    }
}
