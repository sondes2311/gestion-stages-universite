package com.universite.stages.mapper;

import com.universite.stages.data.entity.Observation;
import com.universite.stages.presentation.dto.ObservationDTO;
import com.universite.stages.presentation.dto.ObservationRequestDTO;

import org.springframework.stereotype.Component;

@Component
public class ObservationMapper {

    // 1. Entité vers DTO de réponse
    public ObservationDTO toDTO(Observation observation) {

        if (observation == null) {
            return null;
        }

        return ObservationDTO.builder()
                .id(observation.getId())
                .contenu(observation.getContenu())
                .date(observation.getDate())
                .stageId(observation.getStage() != null
                        ? observation.getStage().getId()
                        : null)
                .build();
    }

    // 2. DTO de requête vers nouvelle entité
    public Observation toEntity(ObservationRequestDTO dto) {

        if (dto == null) {
            return null;
        }

        Observation observation = new Observation();

        observation.setContenu(dto.getContenu());

        return observation;
    }
}