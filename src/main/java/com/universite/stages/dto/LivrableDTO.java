package com.universite.stages.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LivrableDTO {

    private Long id;

    private String nom;

    private String lienUrl;

    private LocalDate dateDepot;

    private Long stageId;
}