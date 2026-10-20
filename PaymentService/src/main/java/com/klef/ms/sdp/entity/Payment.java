package com.klef.ms.sdp.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "payments")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long auctionId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    private String currency;

    private String paymentLinkId;

    @Column(length = 500)
    private String paymentLinkUrl;

    private String razorpayPaymentId;

    private String transactionId;

    private String paymentStatus;

    private String paymentMethod;

    private String customerName;

    private String customerEmail;

    private String customerPhone;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}