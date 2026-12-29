package com.universite.stages.presentation.dto;

import lombok.*;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardDTO {

    // Statistiques globales
    private long totalEtudiants;

    private long totalEnseignants;

    private long totalEntreprises;

    private long totalStages;

    // Affectation des stages
    private long etudiantsAvecStage;

    private long etudiantsSansStage;

    // Affectation des encadrants
    private long etudiantsAvecEncadrant;

    private long etudiantsSansEncadrant;

    // Statistiques par statut
    private long stagesEnCours;

    private long stagesTermines;

    private long stagesValides;

    private long stagesAbandonnes;

    // Pourcentage moyen d'avancement
    private double avancementMoyen;

    // Pourcentage des étudiants ayant un stage
    private double tauxAffectationStages;

    // Pourcentage des étudiants ayant un encadrant
    private double tauxAffectationEncadrants;

    // Données pour les graphiques Angular
    private Map<String, Long> stagesParStatut;

    private Map<String, Long> stagesParEntreprise;
}