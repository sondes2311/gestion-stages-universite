package com.universite.stages.mapper;

import org.springframework.stereotype.Component;

import com.universite.stages.data.entity.Etudiant;
import com.universite.stages.data.entity.Role;
import com.universite.stages.presentation.dto.EtudiantDTO;
import com.universite.stages.presentation.dto.EtudiantRequestDTO;

@Component
public class EtudiantMapper {

    // Entité vers DTO de réponse
    public EtudiantDTO toDTO(Etudiant etudiant) {

        if (etudiant == null) {
            return null;
        }

        return EtudiantDTO.builder()
                .id(etudiant.getId())
                .nom(etudiant.getNom())
                .prenom(etudiant.getPrenom())
                .email(etudiant.getEmail())
                .role(etudiant.getRole())
                .actif(etudiant.isActif())
                .numeroEtudiant(etudiant.getNumeroEtudiant())
                .filiere(etudiant.getFiliere())

                .encadrantId(etudiant.getEncadrant() != null
                        ? etudiant.getEncadrant().getId()
                        : null)

                .encadrantNom(etudiant.getEncadrant() != null
                        ? etudiant.getEncadrant().getNom()
                        : null)

                .encadrantPrenom(etudiant.getEncadrant() != null
                        ? etudiant.getEncadrant().getPrenom()
                        : null)

                .stageId(etudiant.getStage() != null
                        ? etudiant.getStage().getId()
                        : null)

                .build();
    }

    // DTO de requête vers nouvelle entité
    public Etudiant toEntity(EtudiantRequestDTO dto) {

        if (dto == null) {
            return null;
        }

        Etudiant etudiant = new Etudiant();

        updateEntity(etudiant, dto);

        etudiant.setRole(Role.ETUDIANT);
        etudiant.setActif(true);

        return etudiant;
    }

    // Modification d'une entité existante
    public void updateEntity(
            Etudiant etudiant,
            EtudiantRequestDTO dto) {

        etudiant.setNom(dto.getNom());
        etudiant.setPrenom(dto.getPrenom());
        etudiant.setEmail(dto.getEmail());
        etudiant.setNumeroEtudiant(dto.getNumeroEtudiant());
        etudiant.setFiliere(dto.getFiliere());
    }
}