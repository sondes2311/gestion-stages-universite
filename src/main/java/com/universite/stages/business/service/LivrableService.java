package com.universite.stages.business.service;

import com.universite.stages.data.entity.Livrable;
import java.util.List;

public interface LivrableService {

    List<Livrable> findByStageId(Long stageId);

    Livrable findById(Long id);

    Livrable deposerLivrable(Long stageId, Livrable livrable);

    void supprimerLivrable(Long id);
}
