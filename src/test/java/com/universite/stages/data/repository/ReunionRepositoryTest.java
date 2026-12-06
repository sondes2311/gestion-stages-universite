package com.universite.stages.data.repository;

import com.universite.stages.data.entity.Reunion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class ReunionRepositoryTest {

    @Autowired
    private ReunionRepository reunionRepository;

    @Test
    void testEnregistrerEtRecupererReunion() {
        Reunion reunion = new Reunion();

        // Ajouter les champs obligatoires de ton entité Reunion.

        Reunion saved = reunionRepository.save(reunion);

        assertThat(saved.getId()).isNotNull();

        Reunion found = reunionRepository.findById(saved.getId())
                .orElse(null);

        assertThat(found).isNotNull();
    }
}