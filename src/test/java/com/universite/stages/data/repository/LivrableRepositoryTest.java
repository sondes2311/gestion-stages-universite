package com.universite.stages.data.repository;

import com.universite.stages.data.entity.Livrable;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class LivrableRepositoryTest {

    @Autowired
    private LivrableRepository livrableRepository;

    @Test
    void testEnregistrerEtRecupererLivrable() {
        Livrable livrable = new Livrable();

        // Ajouter les champs obligatoires de ton entité Livrable.

        Livrable saved = livrableRepository.save(livrable);

        assertThat(saved.getId()).isNotNull();

        Livrable found = livrableRepository.findById(saved.getId())
                .orElse(null);

        assertThat(found).isNotNull();
    }
}