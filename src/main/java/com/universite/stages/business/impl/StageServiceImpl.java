package com.universite.stages.business.impl;

import com.universite.stages.business.service.StageService;
import com.universite.stages.data.entity.Observation;
import com.universite.stages.data.entity.Stage;
import com.universite.stages.data.entity.StatutStage;
import com.universite.stages.data.repository.ObservationRepository;
import com.universite.stages.data.repository.StageRepository;
import com.universite.stages.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.universite.stages.exception.BusinessException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StageServiceImpl implements StageService {

    private final StageRepository stageRepository;
    private final ObservationRepository observationRepository;

    @Override
    public List<Stage> findAll() {
        return stageRepository.findAll();
    }

    @Override
    public Stage findById(Long id) {
        return stageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stage introuvable"));
    }

    @Override
    public Stage save(Stage stage) {
        return stageRepository.save(stage);
    }

    @Override
    public void declarerAvancement(Long stageId, int pourcentage) {
        if (pourcentage < 0 || pourcentage > 100) {
            throw new IllegalArgumentException("Le pourcentage d'avancement doit être compris entre 0 et 100.");
        }
        Stage stage = findById(stageId);
        stage.setPourcentageAvancement(pourcentage);
        stageRepository.save(stage);
    }

    @Override
    public void validerEtape(Long stageId) {
        Stage stage = findById(stageId);
        if (stage.getPourcentageAvancement() < 100) {
            // On remplace IllegalStateException par BusinessException
            throw new BusinessException("Impossible de valider le stage : l'avancement doit être à 100%.");
        }
        stage.setStatut(StatutStage.VALIDE);
        stageRepository.save(stage);
    }
    @Override
    public void ajouterObservation(Long stageId, Observation observation) {
        Stage stage = findById(stageId);

        observation.setStage(stage);
        observation.setDate(LocalDate.now());

        stage.getObservations().add(observation);

        observationRepository.save(observation);
    }

    @Override
    public List<Observation> getObservations(Long stageId) {
        Stage stage = findById(stageId);
        return stage.getObservations();
    }
}