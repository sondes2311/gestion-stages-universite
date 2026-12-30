package com.universite.stages.presentation.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LivrableDTO {

    private Long id;

    private String nom;

    private String lienUrl;
private String type;
    private LocalDate dateDepot;

    private Long stageId;
}