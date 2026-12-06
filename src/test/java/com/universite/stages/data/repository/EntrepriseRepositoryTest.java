package com.universite.stages.data.repository;

import com.universite.stages.data.entity.Entreprise;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class EntrepriseRepositoryTest {

    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @Test
    void testEnregistrerEtRecupererEntreprise() {
        Entreprise entreprise = new Entreprise();

        // Ajouter ici les champs obligatoires de ton entité Entreprise.
        // Exemple : nom, adresse, secteurActivite...

        Entreprise saved = entrepriseRepository.save(entreprise);

        assertThat(saved.getId()).isNotNull();

        Entreprise found = entrepriseRepository.findById(saved.getId())
                .orElse(null);

        assertThat(found).isNotNull();
    }
}