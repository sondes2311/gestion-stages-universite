package com.universite.stages.data.repository;

import com.universite.stages.data.entity.Etudiant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EtudiantRepository extends JpaRepository<Etudiant, Long> {

    List<Etudiant> findByEncadrantId(Long enseignantId);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);
}