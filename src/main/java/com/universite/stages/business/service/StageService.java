package com.universite.stages.business.service;
import com.universite.stages.data.entity.Observation;
import com.universite.stages.data.entity.Stage;
import java.util.List;

public interface StageService {
    List<Stage> findAll();
    Stage findById(Long id);
    Stage save(Stage stage);
    void declarerAvancement(Long stageId, int pourcentage);
    void validerEtape(Long stageId);
    void ajouterObservation(Long stageId, Observation observation);
    List<Observation> getObservations(Long stageId);
}