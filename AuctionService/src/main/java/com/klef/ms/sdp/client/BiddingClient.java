package com.klef.ms.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;

import com.klef.ms.sdp.dto.BidResponse;

@FeignClient(name = "BiddingService")
public interface BiddingClient {
    @GetMapping("/bid/history/product/{productId}")
    List<BidResponse> getProductBidHistory(@PathVariable("productId") Long productId);
}
