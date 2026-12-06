package com.universite.stages.data.repository;
import com.universite.stages.data.entity.Stage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StageRepository extends JpaRepository<Stage, Long> {
    Optional<Stage> findByEtudiantId(Long etudiantId);
}