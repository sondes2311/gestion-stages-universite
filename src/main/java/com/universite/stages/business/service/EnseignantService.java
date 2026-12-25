package com.universite.stages.business.service;

import com.universite.stages.data.entity.Enseignant;
import com.universite.stages.data.entity.Etudiant;

import java.util.List;

public interface EnseignantService {

    List<Enseignant> findAll();

    Enseignant findById(Long id);

    Enseignant save(Enseignant enseignant);

    List<Etudiant> getEtudiantsAffectes(Long enseignantId);
    void delete(Long id);
    Enseignant deactivate(Long id);
    Enseignant reactivate(Long id);
}
