package com.universite.stages.mapper;

import org.springframework.stereotype.Component;

import com.universite.stages.data.entity.Livrable;
import com.universite.stages.presentation.dto.LivrableDTO;
import com.universite.stages.presentation.dto.LivrableRequestDTO;

@Component
public class LivrableMapper {

    // 1. Entité vers DTO de réponse
    public LivrableDTO toDTO(Livrable livrable) {

        if (livrable == null) {
            return null;
        }

        return LivrableDTO.builder()
                .id(livrable.getId())
                .nom(livrable.getNom())
                .lienUrl(livrable.getLienUrl())
                .dateDepot(livrable.getDateDepot())
                .stageId(livrable.getStage() != null
                        ? livrable.getStage().getId()
                        : null)
                        .type(livrable.getType())
                .build();
    }

    // 2. DTO de requête vers nouvelle entité
    public Livrable toEntity(LivrableRequestDTO dto) {

        if (dto == null) {
            return null;
        }

        Livrable livrable = new Livrable();

        livrable.setNom(dto.getNom());
        livrable.setLienUrl(dto.getLienUrl());
        livrable.setType(dto.getType());

        return livrable;
    }
}