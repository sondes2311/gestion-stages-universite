package com.universite.stages.data.repository;

import com.universite.stages.data.entity.Observation;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class ObservationRepositoryTest {

    @Autowired
    private ObservationRepository observationRepository;

    @Test
    void testEnregistrerEtRecupererObservation() {
        Observation observation = new Observation();

        // Ajouter les champs obligatoires de ton entité Observation.

        Observation saved = observationRepository.save(observation);

        assertThat(saved.getId()).isNotNull();

        Observation found = observationRepository.findById(saved.getId())
                .orElse(null);

        assertThat(found).isNotNull();
    }
}