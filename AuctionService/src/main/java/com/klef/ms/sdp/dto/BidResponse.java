package com.klef.ms.sdp.dto;

import lombok.Data;

@Data
public class BidResponse {
    private Long bidID;
    private Long userId;
    private Long productId;
    private Long roomId;
    private Double amount;
}
