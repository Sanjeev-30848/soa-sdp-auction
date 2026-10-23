package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.InvitationRequest;

public interface NotificationService {
	
    void sendNotification(InvitationRequest request);
    
}