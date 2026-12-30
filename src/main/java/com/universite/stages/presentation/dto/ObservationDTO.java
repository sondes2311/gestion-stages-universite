package com.universite.stages.presentation.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObservationDTO {

    private Long id;

    private String contenu;

    private LocalDate date;

    private Long stageId;
}