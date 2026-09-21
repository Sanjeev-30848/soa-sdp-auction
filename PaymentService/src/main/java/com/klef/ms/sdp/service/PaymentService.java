package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.CreatePaymentRequest;
import com.klef.ms.sdp.dto.OrderResponse;
import com.klef.ms.sdp.dto.PaymentResponse;
import com.klef.ms.sdp.dto.PaymentVerificationRequest;

public interface PaymentService {

    OrderResponse createPaymentLink(CreatePaymentRequest request);
    

    PaymentResponse getPaymentById(Long id);
    

    PaymentResponse getPaymentByLinkId(String paymentLinkId);

    
    PaymentResponse verifyPayment(PaymentVerificationRequest request);
    

    void handleWebhook(String payload,String signature);
}