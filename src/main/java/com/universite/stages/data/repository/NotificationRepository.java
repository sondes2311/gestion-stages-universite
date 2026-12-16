package com.universite.stages.data.repository;

import com.universite.stages.data.entity.Notification;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    // Find all notifications for a user
    List<Notification> findByDestinataireIdOrderByDateCreationDescIdDesc(
            Long userId
    );

    // Find a specific notification owned by a user
    Optional<Notification> findByIdAndDestinataireId(
            Long id,
            Long userId
    );

    // Count unread notifications
    long countByDestinataireIdAndLueFalse(
            Long userId
    );

    // Find unread notifications
    List<Notification> findByDestinataireIdAndLueFalse(
            Long userId
    );

    // Delete notifications when deleting a user
    void deleteByDestinataireId(
            Long userId
    );
}