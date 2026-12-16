package com.universite.stages.business.service;
import com.universite.stages.data.entity.Etudiant;
import java.util.List;

public interface EtudiantService {
    List<Etudiant> findAll();
    Etudiant findById(Long id);
    Etudiant save(Etudiant etudiant);
    void delete(Long id);
    void affecterEnseignant(Long etudiantId, Long enseignantId);
    Etudiant deactivate(Long id);
    Etudiant reactivate(Long id);
}