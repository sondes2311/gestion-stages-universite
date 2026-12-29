package com.universite.stages.mapper;

import com.universite.stages.data.entity.Stage;
import com.universite.stages.data.entity.Etudiant;
import com.universite.stages.data.entity.Entreprise;
import com.universite.stages.data.entity.Enseignant;
import com.universite.stages.data.entity.StatutStage;

import com.universite.stages.presentation.dto.StageDTO;
import com.universite.stages.presentation.dto.StageRequestDTO;

import org.springframework.stereotype.Component;

@Component
public class StageMapper {

    // 1. Entité vers DTO de réponse
    public StageDTO toDTO(Stage stage) {

        if (stage == null) {
            return null;
        }

        Etudiant etudiant = stage.getEtudiant();
        Entreprise entreprise = stage.getEntreprise();

        Enseignant encadrant = etudiant != null
                ? etudiant.getEncadrant()
                : null;

        return StageDTO.builder()

                .id(stage.getId())
                .sujet(stage.getSujet())
                .dateDebut(stage.getDateDebut())
                .dateFin(stage.getDateFin())
                .statut(stage.getStatut())
                .pourcentageAvancement(
                        stage.getPourcentageAvancement()
                )

                // Informations étudiant
                .etudiantId(etudiant != null
                        ? etudiant.getId() : null)

                .etudiantNom(etudiant != null
                        ? etudiant.getNom() : null)

                .etudiantPrenom(etudiant != null
                        ? etudiant.getPrenom() : null)

                // Informations entreprise
                .entrepriseId(entreprise != null
                        ? entreprise.getId() : null)

                .entrepriseNom(entreprise != null
                        ? entreprise.getNom() : null)

                // Informations encadrant
                .encadrantId(encadrant != null
                        ? encadrant.getId() : null)

                .encadrantNom(encadrant != null
                        ? encadrant.getNom() : null)

                .encadrantPrenom(encadrant != null
                        ? encadrant.getPrenom() : null)

                .build();
    }

    // 2. DTO vers nouvelle entité
    public Stage toEntity(
            StageRequestDTO dto,
            Etudiant etudiant,
            Entreprise entreprise) {

        if (dto == null) {
            return null;
        }

        Stage stage = new Stage();

        updateEntity(stage, dto, etudiant, entreprise);

        // Valeurs initiales
        stage.setStatut(StatutStage.EN_COURS);
        stage.setPourcentageAvancement(0);

        return stage;
    }

    // 3. Modifier une entité existante
    public void updateEntity(
            Stage stage,
            StageRequestDTO dto,
            Etudiant etudiant,
            Entreprise entreprise) {

        stage.setSujet(dto.getSujet());
        stage.setDateDebut(dto.getDateDebut());
        stage.setDateFin(dto.getDateFin());

        stage.setEtudiant(etudiant);
        stage.setEntreprise(entreprise);
    }
}