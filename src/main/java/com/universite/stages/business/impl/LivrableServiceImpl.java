package com.universite.stages.business.impl;

import com.universite.stages.business.service.LivrableService;
import com.universite.stages.data.entity.Livrable;
import com.universite.stages.data.entity.Stage;
import com.universite.stages.data.repository.LivrableRepository;
import com.universite.stages.data.repository.StageRepository;
import com.universite.stages.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class LivrableServiceImpl implements LivrableService {

    private final LivrableRepository livrableRepository;
    private final StageRepository stageRepository;

    @Override
    public List<Livrable> findByStageId(Long stageId) {

        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Internship not found"));

        return stage.getLivrables();
    }

    @Override
    public Livrable findById(Long id) {
        return livrableRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Deliverable not found"));
    }

    @Override
    public Livrable deposerLivrable(Long stageId, Livrable livrable) {

        Stage stage = stageRepository.findById(stageId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Internship not found"));

        livrable.setStage(stage);
        livrable.setDateDepot(LocalDate.now());

        stage.getLivrables().add(livrable);

        return livrableRepository.save(livrable);
    }

    @Override
    public void supprimerLivrable(Long id) {

        Livrable livrable = findById(id);

        Stage stage = livrable.getStage();

        if (stage != null) {
            stage.getLivrables().remove(livrable);
        }

        livrableRepository.delete(livrable);
    }
}
