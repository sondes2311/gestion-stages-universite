package com.universite.stages.business.impl;

import com.universite.stages.business.service.EtudiantService;
import com.universite.stages.data.entity.Enseignant;
import com.universite.stages.data.entity.Etudiant;
import com.universite.stages.data.repository.EnseignantRepository;
import com.universite.stages.data.repository.EtudiantRepository;
import com.universite.stages.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.universite.stages.exception.BusinessException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EtudiantServiceImpl implements EtudiantService {

    private final EtudiantRepository etudiantRepository;
    private final EnseignantRepository enseignantRepository;

    @Override
    public List<Etudiant> findAll() {
        return etudiantRepository.findAll();
    }

    @Override
    public Etudiant findById(Long id) {
        return etudiantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Étudiant introuvable avec l'id : " + id));
    }

    @Override
    public Etudiant save(Etudiant etudiant) {

        if (etudiant.getId() == null) {
            if (etudiantRepository.existsByEmail(etudiant.getEmail())) {
                throw new BusinessException(
                        "Un étudiant avec cet email existe déjà."
                );
            }
        } else {
            if (etudiantRepository.existsByEmailAndIdNot(
                    etudiant.getEmail(), etudiant.getId())) {
                throw new BusinessException(
                        "Cet email est déjà utilisé par un autre étudiant."
                );
            }
        }

        return etudiantRepository.save(etudiant);
    }

    @Override
    public void delete(Long id) {
        if (!etudiantRepository.existsById(id)) {
            throw new ResourceNotFoundException("Impossible de supprimer : Étudiant introuvable");
        }
        etudiantRepository.deleteById(id);
    }

    @Override
    public void affecterEnseignant(Long etudiantId, Long enseignantId) {
        Etudiant etudiant = findById(etudiantId);
        Enseignant enseignant = enseignantRepository.findById(enseignantId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant introuvable"));
        etudiant.setEncadrant(enseignant);
        etudiantRepository.save(etudiant);
    }
}