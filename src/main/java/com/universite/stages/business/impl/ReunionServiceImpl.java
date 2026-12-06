package com.universite.stages.business.impl;

import com.universite.stages.business.service.ReunionService;
import com.universite.stages.data.entity.Reunion;
import com.universite.stages.data.entity.Stage;
import com.universite.stages.data.repository.ReunionRepository;
import com.universite.stages.data.repository.StageRepository;
import com.universite.stages.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.universite.stages.exception.BusinessException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ReunionServiceImpl implements ReunionService {

    private final ReunionRepository reunionRepository;
    private final StageRepository stageRepository;

    @Override
    public List<Reunion> findByStageId(Long stageId) {
        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage introuvable"));
        return stage.getReunions();
    }

    @Override
    public Reunion planifierReunion(Reunion reunion) {

        if (reunion.getStage() == null ||
                reunion.getStage().getId() == null) {
            throw new BusinessException(
                    "Un stage doit être associé à la réunion."
            );
        }

        Stage stage = stageRepository.findById(reunion.getStage().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Stage introuvable"));

        reunion.setStage(stage);
        stage.getReunions().add(reunion);

        return reunionRepository.save(reunion);
    }

    @Override
    public void annulerReunion(Long id) {
        Reunion reunion = reunionRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Réunion introuvable"));

        Stage stage = reunion.getStage();

        if (stage != null) {
            stage.getReunions().remove(reunion);
        }

        reunionRepository.delete(reunion);
    }
}