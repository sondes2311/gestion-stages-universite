package com.universite.stages.business.impl;

import com.universite.stages.business.service.EnseignantService;
import com.universite.stages.data.entity.Enseignant;
import com.universite.stages.data.entity.Etudiant;
import com.universite.stages.data.repository.EnseignantRepository;
import com.universite.stages.data.repository.EtudiantRepository;
import com.universite.stages.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnseignantServiceImpl implements EnseignantService {

    private final EnseignantRepository enseignantRepository;
    private final EtudiantRepository etudiantRepository;

    @Override
    public List<Enseignant> findAll() {
        return enseignantRepository.findAll();
    }

    @Override
    public Enseignant findById(Long id) {
        return enseignantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
    }

    @Override
    @Transactional
    public Enseignant save(Enseignant enseignant) {
        return enseignantRepository.save(enseignant);
    }

    @Override
    public List<Etudiant> getEtudiantsAffectes(Long enseignantId) {
        findById(enseignantId); // Verify the teacher exists
        return etudiantRepository.findByEncadrantId(enseignantId);
    }

    @Override
    @Transactional
    public void delete(Long id) {

        Enseignant enseignant = findById(id);

        if (!getEtudiantsAffectes(id).isEmpty()) {

            throw new IllegalStateException(
                "Cannot delete this teacher: "
                + "students are still assigned to them."
            );
        }

        enseignantRepository.delete(enseignant);
    }

    @Override
    @Transactional
    public Enseignant deactivate(Long id) {
        Enseignant enseignant = findById(id);
        if (!enseignant.isActif()) {
            throw new IllegalStateException("Ce compte est déjà désactivé.");
        }
        enseignant.setActif(false);
        return enseignantRepository.save(enseignant);
    }

    @Override
    @Transactional
    public Enseignant reactivate(Long id) {
        Enseignant enseignant = findById(id);
        if (enseignant.isActif()) {
            throw new IllegalStateException("Ce compte est déjà actif.");
        }
        enseignant.setActif(true);
        return enseignantRepository.save(enseignant);
    }
}
