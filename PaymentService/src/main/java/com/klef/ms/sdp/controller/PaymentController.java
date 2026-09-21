package com.klef.ms.sdp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.klef.ms.sdp.dto.CreatePaymentRequest;
import com.klef.ms.sdp.dto.OrderResponse;
import com.klef.ms.sdp.dto.PaymentResponse;
import com.klef.ms.sdp.dto.PaymentVerificationRequest;
import com.klef.ms.sdp.service.PaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;


    // =========================================================
    // CREATE PAYMENT LINK
    // =========================================================
    @PostMapping("/create-link")
    public ResponseEntity<OrderResponse> createPaymentLink( @Valid @RequestBody CreatePaymentRequest request) {

        OrderResponse orderResponse = paymentService.createPaymentLink(request);

        return ResponseEntity.ok(orderResponse);
    }


    // =========================================================
    // VERIFY PAYMENT
    // =========================================================

    @PostMapping("/verify")
    public ResponseEntity<PaymentResponse> verifyPayment(
            @Valid @RequestBody PaymentVerificationRequest request) {

    	PaymentResponse response= paymentService.verifyPayment(request);
    	
    	return ResponseEntity.ok(response); 
    	
    }


    // =========================================================
    // RAZORPAY WEBHOOK
    // =========================================================

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(
            @RequestHeader("X-Razorpay-Signature") String signature,
            @RequestBody String payload) {

        paymentService.handleWebhook(
                payload,
                signature
        );

        return ResponseEntity.ok("Webhook processed successfully");
    }


    // =========================================================
    // GET PAYMENT BY ID
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                paymentService.getPaymentById(id)
        );
    }


    // =========================================================
    // GET PAYMENT BY PAYMENT LINK ID
    // =========================================================

    @GetMapping("/link/{paymentLinkId}")
    public ResponseEntity<PaymentResponse> getPaymentByLinkId(
            @PathVariable String paymentLinkId) {

        return ResponseEntity.ok(
                paymentService.getPaymentByLinkId(paymentLinkId)
        );
    }
}