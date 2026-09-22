package com.klef.ms.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.klef.ms.sdp.dto.NotificationRequest;

@FeignClient(
        name = "NOTIFICATION-SERVICE",
        url = "${notification.service.url}"
)
public interface NotificationClient {

    @PostMapping("/notifications/send")
    void sendNotification(
            @RequestBody NotificationRequest request);
}