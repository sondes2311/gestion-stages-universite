package com.universite.stages.mapper;

import com.universite.stages.data.entity.Reunion;
import com.universite.stages.data.entity.Stage;

import com.universite.stages.presentation.dto.ReunionDTO;
import com.universite.stages.presentation.dto.ReunionRequestDTO;

import org.springframework.stereotype.Component;

@Component
public class ReunionMapper {

    // 1. Entité vers DTO de réponse
    public ReunionDTO toDTO(Reunion reunion) {

        if (reunion == null) {
            return null;
        }

        return ReunionDTO.builder()
                .id(reunion.getId())
                .titre(reunion.getTitre())
                .dateHeure(reunion.getDateHeure())
                .stageId(reunion.getStage() != null
                        ? reunion.getStage().getId()
                        : null)
                .build();
    }

    // 2. DTO de requête vers nouvelle entité
    public Reunion toEntity(
            ReunionRequestDTO dto,
            Stage stage) {

        if (dto == null) {
            return null;
        }

        Reunion reunion = new Reunion();

        reunion.setTitre(dto.getTitre());
        reunion.setDateHeure(dto.getDateHeure());
        reunion.setStage(stage);

        return reunion;
    }
}