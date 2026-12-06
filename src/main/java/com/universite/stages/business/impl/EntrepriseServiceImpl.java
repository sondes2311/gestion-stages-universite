package com.universite.stages.business.impl;

import com.universite.stages.business.service.EntrepriseService;
import com.universite.stages.data.entity.Entreprise;
import com.universite.stages.data.repository.EntrepriseRepository;
import com.universite.stages.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.universite.stages.exception.BusinessException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class EntrepriseServiceImpl implements EntrepriseService {

    private final EntrepriseRepository entrepriseRepository;

    @Override
    public List<Entreprise> findAll() {
        return entrepriseRepository.findAll();
    }

    @Override
    public Entreprise findById(Long id) {
        return entrepriseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise introuvable"));
    }

    @Override
    public Entreprise save(Entreprise entreprise) {
        return entrepriseRepository.save(entreprise);
    }

    @Override
    public void delete(Long id) {
        Entreprise entreprise = entrepriseRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Entreprise introuvable"));

        if (!entreprise.getStages().isEmpty()) {
            throw new BusinessException(
                    "Impossible de supprimer cette entreprise : elle possède des stages associés."
            );
        }

        entrepriseRepository.delete(entreprise);
    }
}