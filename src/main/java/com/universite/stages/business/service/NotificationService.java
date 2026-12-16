package com.universite.stages.business.service;

import com.universite.stages.data.entity.Notification;
import com.universite.stages.data.entity.TypeNotification;

import java.util.List;

public interface NotificationService {

    Notification create(
            Long userId,
            String title,
            String message,
            TypeNotification type,
            String link
    );

    List<Notification> findByUserId(Long userId);

    long countUnread(Long userId);

    Notification markAsRead(Long id, Long userId);

    void markAllAsRead(Long userId);

    void delete(Long id, Long userId);

    void deleteByUserId(Long userId);
}