package com.universite.stages.mapper;

import com.universite.stages.data.entity.Notification;
import com.universite.stages.presentation.dto.NotificationDTO;

import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    // Convert entity to DTO
    public NotificationDTO toDTO(
            Notification notification
    ) {

        return NotificationDTO.builder()

                .id(notification.getId())

                .titre(notification.getTitre())

                .message(notification.getMessage())

                .type(notification.getType())

                .dateCreation(
                        notification.getDateCreation()
                )

                .lue(notification.isLue())

                .lien(notification.getLien())

                .build();
    }
}