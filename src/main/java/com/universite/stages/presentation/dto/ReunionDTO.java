package com.universite.stages.presentation.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReunionDTO {

    private Long id;

    private String titre;

    private LocalDateTime dateHeure;

    private Long stageId;
}