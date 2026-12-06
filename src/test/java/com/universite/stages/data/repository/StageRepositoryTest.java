package com.universite.stages.data.repository;

import com.universite.stages.data.entity.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class StageRepositoryTest {

    @Autowired
    private StageRepository stageRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Test
    void testEnregistrerStageAvecEtudiant() {
        Etudiant etudiant = new Etudiant();
        etudiant.setNom("Trabelsi");
        etudiant.setPrenom("Ali");
        etudiant.setEmail("ali.stage@test.com");
        etudiant.setMotDePasse("password123");
        etudiant.setRole(Role.ETUDIANT);
        etudiant.setNumeroEtudiant("ETU001");
        etudiant.setFiliere("GLID");

        etudiantRepository.save(etudiant);

        Stage stage = new Stage();
        stage.setEtudiant(etudiant);

        // Ajouter ici les autres champs obligatoires de Stage.

        Stage saved = stageRepository.save(stage);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getEtudiant()).isNotNull();
        assertThat(saved.getEtudiant().getEmail())
                .isEqualTo("ali.stage@test.com");
    }
}