package com.universite.stages.data.repository;

import com.universite.stages.data.entity.Reunion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReunionRepository
        extends JpaRepository<Reunion, Long> {
}