package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.NotificationRequest;

public interface NotificationService {

	
	
    void sendNotification(NotificationRequest request);
    
}