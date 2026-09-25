package com.klef.ms.sdp.service;

import java.time.LocalDateTime;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.klef.ms.sdp.dto.NotificationRequest;
import com.klef.ms.sdp.entity.Notification;
import com.klef.ms.sdp.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    private final JavaMailSender mailSender;

    @Override
    public void sendNotification(NotificationRequest request) {

        // 1. Save notification as PENDING

        Notification notification = Notification.builder()
                .userId(request.getUserId())
                .customerName(request.getCustomerName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .subject(request.getSubject())
                .message(request.getMessage())
                .notificationType(request.getNotificationType())
                .status("PENDING")
                .build();

        notification = notificationRepository.save(notification);

        try {

            // 2. Create email

            SimpleMailMessage mail = new SimpleMailMessage();

            mail.setTo(request.getEmail());
            mail.setSubject(request.getSubject());
            mail.setText(request.getMessage());

            // 3. Send email

            mailSender.send(mail);

            // 4. Email successful

            notification.setStatus("SENT");
            notification.setSentAt(LocalDateTime.now());

            notificationRepository.save(notification);

        } catch (Exception e) {

            // 5. Email failed

            notification.setStatus("FAILED");
            notification.setFailureReason(e.getMessage());

            notificationRepository.save(notification);

            throw new RuntimeException(
                    "Failed to send email: " + e.getMessage(), e);
        }
    }
}