package com.klef.ms.sdp.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class AuctionRoomResponse {
    private String status;
    private Long currentProductId;
    private LocalDateTime endTime;
}
