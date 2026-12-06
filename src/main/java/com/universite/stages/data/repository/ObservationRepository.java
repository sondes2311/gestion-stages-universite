package com.universite.stages.data.repository;

import com.universite.stages.data.entity.Observation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ObservationRepository
        extends JpaRepository<Observation, Long> {
}