package com.klef.ms.sdp.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {

    private Long id;

    private Long userId;

    private Long auctionId;

    private BigDecimal amount;

    private String currency;

    private String paymentLinkId;

    private String paymentLinkUrl;

    private String razorpayPaymentId;

    private String transactionId;

    private String paymentStatus;

    private String paymentMethod;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}