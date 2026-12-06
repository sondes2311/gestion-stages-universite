package com.universite.stages.data.repository;

import com.universite.stages.data.entity.Livrable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LivrableRepository
        extends JpaRepository<Livrable, Long> {
}