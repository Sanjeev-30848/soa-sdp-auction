package com.klef.ms.sdp.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "notifications")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String customerName;

    private String email;

    private String phone;

    private String subject;

    @Column(length = 2000)
    private String message;

    private String notificationType;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime sentAt;

    @Column(length = 1000)
    private String failureReason;

    @PrePersist
    public void onCreate() {

        createdAt = LocalDateTime.now();
    }
}