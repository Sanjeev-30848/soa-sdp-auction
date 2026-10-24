package com.klef.ms.sdp.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.klef.ms.sdp.dto.BidResponse;
import com.klef.ms.sdp.dto.WinnerResponse;

@FeignClient(name = "BiddingService")
public interface BiddingClient {

    @GetMapping("/bid/history/product/{productId}")
    List<BidResponse> getProductBidHistory(@PathVariable("productId") Long productId);
    
    // ---> ADD THIS NEW METHOD <---
    @PostMapping("/bid/settle/{productId}")
    WinnerResponse settleWinner(@PathVariable("productId") Long productId);
}