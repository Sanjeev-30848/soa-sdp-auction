package com.klef.ms.sdp.service;

import java.time.LocalDateTime;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.klef.ms.sdp.dto.InvitationRequest;
import com.klef.ms.sdp.dto.NotificationRequest;
import com.klef.ms.sdp.entity.Notification;
import com.klef.ms.sdp.entity.NotificationType;
import com.klef.ms.sdp.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    private final JavaMailSender mailSender;

    @Override
    public void sendNotification(InvitationRequest request) {

        String subject;
        String message;

        // 1. Generate subject and message based on notification type
        switch (request.getNotificationType()) {

            case "ROOM_INVITATION":
                subject = "You're invited to an auction!";
                message = "You have been invited to join an auction room.";
                break;

            case "AUCTION_WON":
                subject = "Congratulations! You won!";
                message = "Congratulations! You have won the auction.";
                break;

            case "PAYMENT_SUCCESS":
                subject = "Payment Successful";
                message = "Your payment was completed successfully.";
                break;

            case "PAYMENT_FAILED":
                subject = "Payment Failed";
                message = "Your payment could not be completed.";
                break;

            case "BID_OUTBID":
                subject = "You've been outbid!";
                message = "Another user has placed a higher bid. "
                        + "Visit the auction to check the latest bid.";
                break;

            case "AUCTION_STARTED":
                subject = "Auction Started";
                message = "The auction has started. Join now to participate.";
                break;

            case "AUCTION_ENDED":
                subject = "Auction Ended";
                message = "The auction has ended. Check the results.";
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported notification type: "
                                + request.getNotificationType());
        }

        // 2. Save notification as PENDING
        Notification notification = Notification.builder()
                .email(request.getEmail())
                .subject(subject)
                .message(message)
                .notificationType(NotificationType.valueOf(request.getNotificationType()))
                .status("PENDING")
                .build();

        notification = notificationRepository.save(notification);

        try {

            // 3. Create email
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(request.getEmail());
            mail.setSubject(subject);
            mail.setText(message);

            // 4. Send email
            mailSender.send(mail);

            // 5. Update status after successful sending
            notification.setStatus("SENT");
            notification.setSentAt(LocalDateTime.now());

            notificationRepository.save(notification);

        } catch (Exception e) {

            // 6. Track email failure
            notification.setStatus("FAILED");
            notification.setFailureReason(e.getMessage());

            notificationRepository.save(notification);

            throw new RuntimeException(
                    "Failed to send email: " + e.getMessage(), e);
        }
    }
}