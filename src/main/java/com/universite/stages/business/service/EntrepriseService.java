package com.universite.stages.business.service;
import com.universite.stages.data.entity.Entreprise;
import java.util.List;

public interface EntrepriseService {
    List<Entreprise> findAll();
    Entreprise findById(Long id);
    Entreprise save(Entreprise entreprise);
    void delete(Long id);
}