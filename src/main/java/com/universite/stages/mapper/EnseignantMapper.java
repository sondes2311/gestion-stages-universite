package com.universite.stages.mapper;

import com.universite.stages.data.entity.Enseignant;
import com.universite.stages.data.entity.Role;
import com.universite.stages.presentation.dto.EnseignantDTO;
import com.universite.stages.presentation.dto.EnseignantRequestDTO;
import org.springframework.stereotype.Component;

@Component
public class EnseignantMapper {

    // Entité vers DTO de réponse
    public EnseignantDTO toDTO(Enseignant enseignant) {

        if (enseignant == null) {
            return null;
        }

        return EnseignantDTO.builder()
                .id(enseignant.getId())
                .nom(enseignant.getNom())
                .prenom(enseignant.getPrenom())
                .email(enseignant.getEmail())
                .role(enseignant.getRole())
                .actif(enseignant.isActif())
                .departement(enseignant.getDepartement())
                .build();
    }

    // DTO de requête vers nouvelle entité
    public Enseignant toEntity(EnseignantRequestDTO dto) {

        if (dto == null) {
            return null;
        }

        Enseignant enseignant = new Enseignant();

        updateEntity(enseignant, dto);

        enseignant.setRole(Role.ENSEIGNANT);
        enseignant.setActif(true);

        return enseignant;
    }

    // Modification d'une entité existante
    public void updateEntity(
            Enseignant enseignant,
            EnseignantRequestDTO dto) {

        enseignant.setNom(dto.getNom());
        enseignant.setPrenom(dto.getPrenom());
        enseignant.setEmail(dto.getEmail());
        enseignant.setDepartement(dto.getDepartement());
    }
}