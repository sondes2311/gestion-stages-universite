package com.universite.stages.presentation.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntrepriseDTO {

    private Long id;

    private String nom;

    private String adresse;

    private String secteur;

    private String image;
}