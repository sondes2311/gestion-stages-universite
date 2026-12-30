package com.universite.stages.presentation.dto;

import com.universite.stages.data.entity.TypeNotification;

import lombok.Getter;
import lombok.Setter;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDTO {

    private Long id;

    private String titre;

    private String message;

    private TypeNotification type;

    private LocalDateTime dateCreation;

    private boolean lue;

    private String lien;
}