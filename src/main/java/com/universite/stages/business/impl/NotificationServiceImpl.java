package com.universite.stages.business.service.impl;

import com.universite.stages.business.service.NotificationService;

import com.universite.stages.data.entity.Notification;
import com.universite.stages.data.entity.TypeNotification;
import com.universite.stages.data.entity.Utilisateur;

import com.universite.stages.data.repository.NotificationRepository;
import com.universite.stages.data.repository.UtilisateurRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationServiceImpl
        implements NotificationService {

    private final NotificationRepository notificationRepository;

    private final UtilisateurRepository utilisateurRepository;


    // Create a notification
    @Override
    public Notification create(
            Long userId,
            String title,
            String message,
            TypeNotification type,
            String link
    ) {

        Utilisateur recipient = utilisateurRepository
                .findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Destinataire introuvable."
                        )
                );

        Notification notification = new Notification();

        notification.setTitre(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setLien(link);
        notification.setDateCreation(LocalDateTime.now());
        notification.setLue(false);
        notification.setDestinataire(recipient);

        return notificationRepository.save(notification);
    }


    // Find all user notifications
    @Override
    @Transactional(readOnly = true)
    public List<Notification> findByUserId(Long userId) {

        return notificationRepository
                .findByDestinataireIdOrderByDateCreationDescIdDesc(
                        userId
                );
    }


    // Count unread notifications
    @Override
    @Transactional(readOnly = true)
    public long countUnread(Long userId) {

        return notificationRepository
                .countByDestinataireIdAndLueFalse(userId);
    }


    // Find an owned notification
    private Notification findOwnedNotification(
            Long id,
            Long userId
    ) {

        return notificationRepository
                .findByIdAndDestinataireId(id, userId)
                .orElseThrow(() ->
                        new org.springframework.web.server.ResponseStatusException(
                                org.springframework.http.HttpStatus.NOT_FOUND,
                                "Notification introuvable."
                        )
                );
    }


    // Mark one notification as read
    @Override
    public Notification markAsRead(
            Long id,
            Long userId
    ) {

        Notification notification =
                findOwnedNotification(id, userId);

        notification.setLue(true);

        return notificationRepository.save(notification);
    }


    // Mark all user notifications as read
    @Override
    public void markAllAsRead(Long userId) {

        List<Notification> notifications =
                notificationRepository
                        .findByDestinataireIdAndLueFalse(userId);

        notifications.forEach(
                notification -> notification.setLue(true)
        );

        notificationRepository.saveAll(notifications);
    }


    // Delete one user notification
    @Override
    public void delete(Long id, Long userId) {

        Notification notification =
                findOwnedNotification(id, userId);

        notificationRepository.delete(notification);
    }


    // Delete all notifications belonging to a user
    @Override
    public void deleteByUserId(Long userId) {

        notificationRepository.deleteByDestinataireId(userId);
    }
}