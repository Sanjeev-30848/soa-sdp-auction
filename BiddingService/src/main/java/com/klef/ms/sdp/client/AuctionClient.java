package com.klef.ms.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "AuctionService")
public interface AuctionClient {

    @GetMapping("/auction/roomexists/{id}")
    boolean checkRoomExists(@PathVariable("id") Long id);
}