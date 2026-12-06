package com.universite.stages.data.repository;

import com.universite.stages.data.entity.Etudiant;
import com.universite.stages.data.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class EtudiantRepositoryTest {

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Test
    void testEnregistrerEtudiant() {

        Etudiant etudiant = new Etudiant();

        etudiant.setNom("Naifar");
        etudiant.setPrenom("Rihem");
        etudiant.setEmail("rihem.test@gmail.com");
        etudiant.setMotDePasse("123456");
        etudiant.setRole(Role.ETUDIANT);
        etudiant.setNumeroEtudiant("ETU001");
        etudiant.setFiliere("GLID");

        Etudiant saved = etudiantRepository.save(etudiant);

        assertNotNull(saved.getId());

        Etudiant trouve = etudiantRepository
                .findById(saved.getId())
                .orElse(null);

        assertNotNull(trouve);
        assertEquals("rihem.test@gmail.com", trouve.getEmail());
    }
}