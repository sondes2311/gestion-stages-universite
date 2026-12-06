package com.universite.stages.business.service;
import com.universite.stages.data.entity.Reunion;
import java.util.List;

public interface ReunionService {
    List<Reunion> findByStageId(Long stageId);
    Reunion planifierReunion(Reunion reunion);
    void annulerReunion(Long id);
}