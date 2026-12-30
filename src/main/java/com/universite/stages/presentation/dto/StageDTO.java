package com.universite.stages.presentation.dto;

import com.universite.stages.data.entity.StatutStage;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StageDTO {

    private Long id;

    private String sujet;

    private LocalDate dateDebut;

    private LocalDate dateFin;

    private StatutStage statut;

    private int pourcentageAvancement;

    // Informations de l'étudiant
    private Long etudiantId;

    private String etudiantNom;

    private String etudiantPrenom;

    // Informations de l'entreprise
    private Long entrepriseId;

    private String entrepriseNom;

    // Informations de l'encadrant
    private Long encadrantId;

    private String encadrantNom;

    private String encadrantPrenom;
}