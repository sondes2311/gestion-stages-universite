package com.universite.stages.data.repository;

import com.universite.stages.data.entity.Enseignant;
import com.universite.stages.data.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class EnseignantRepositoryTest {

    @Autowired
    private EnseignantRepository enseignantRepository;

    @Test
    void testEnregistrerEtRecupererEnseignant() {
        Enseignant enseignant = new Enseignant();
        enseignant.setNom("Ben Ali");
        enseignant.setPrenom("Ahmed");
        enseignant.setEmail("ahmed.enseignant@test.com");
        enseignant.setMotDePasse("password123");
        enseignant.setRole(Role.ENSEIGNANT);
        enseignant.setDepartement("Informatique");

        Enseignant saved = enseignantRepository.save(enseignant);

        assertThat(saved.getId()).isNotNull();

        Enseignant found = enseignantRepository.findById(saved.getId())
                .orElse(null);

        assertThat(found).isNotNull();
        assertThat(found.getEmail()).isEqualTo("ahmed.enseignant@test.com");
        assertThat(found.getDepartement()).isEqualTo("Informatique");
    }
}