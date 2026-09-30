package com.klef.ms.sdp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klef.ms.sdp.entity.Notification;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

}