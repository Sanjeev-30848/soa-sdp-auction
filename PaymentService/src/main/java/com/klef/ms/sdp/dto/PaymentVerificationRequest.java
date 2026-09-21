package com.klef.ms.sdp.dto;

import jakarta.validation.constraints.NotBlank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentVerificationRequest {

    @NotBlank(message = "Payment Link ID is required")
    private String paymentLinkId;

    @NotBlank(message = "Payment Link Reference ID is required")
    private String paymentLinkReferenceId;

    @NotBlank(message = "Payment Link Status is required")
    private String paymentLinkStatus;

    @NotBlank(message = "Razorpay Payment ID is required")
    private String razorpayPaymentId;

    @NotBlank(message = "Razorpay Signature is required")
    private String razorpaySignature;
}