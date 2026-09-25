package com.klef.ms.sdp.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private Long paymentId;

    private String currency;
    
    private BigDecimal amount;
    
    private String paymentLinkId;

    private String paymentLinkUrl;

    private String status;

    private String message;
}