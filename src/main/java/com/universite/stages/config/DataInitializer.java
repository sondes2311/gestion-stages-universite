package com.universite.stages.config;

import com.universite.stages.data.entity.*;
import com.universite.stages.data.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import java.time.LocalDate;

@Component
@Profile("dev")
@Order(1)
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final EtudiantRepository etudiantRepo;
    private final EnseignantRepository enseignantRepo;
    private final EntrepriseRepository entrepriseRepo;
    private final StageRepository stageRepo;

    @Override
    public void run(String... args) throws Exception {
        if (etudiantRepo.count() == 0) {
            // 1. Création d'un enseignant
            Enseignant ens = new Enseignant();
            ens.setNom("Dupont");
            ens.setPrenom("Jean");
            ens.setEmail("jean.dupont@univ.fr");
            ens.setRole(Role.ENSEIGNANT);
            enseignantRepo.save(ens);

            // 2. Création d'un étudiant
            Etudiant etu = new Etudiant();
            etu.setNom("Martin");
            etu.setPrenom("Alice");
            etu.setEmail("alice.martin@etu.fr");
            etu.setRole(Role.ETUDIANT);
            etu.setNumeroEtudiant("ETU2026001");
            etu.setFiliere("Informatique");
            etu.setEncadrant(ens);
            etudiantRepo.save(etu);

            // 3. Création d'une entreprise
            Entreprise ent = new Entreprise();
            ent.setNom("TechCorp");
            ent.setAdresse("Tunis");
            ent.setSecteur("Développement Logiciel");
            entrepriseRepo.save(ent);

            // 4. Création d'un stage
            Stage stage = new Stage();
            stage.setSujet("Développement d'une application Spring Boot");
            stage.setDateDebut(LocalDate.now());
            stage.setDateFin(LocalDate.now().plusMonths(6));
            stage.setStatut(StatutStage.EN_COURS);
            stage.setPourcentageAvancement(10);
            stage.setEtudiant(etu);
            stage.setEntreprise(ent);
            etu.setStage(stage);
            ent.getStages().add(stage);
            stageRepo.save(stage);

            System.out.println("✅ Données de test initialisées avec succès !");
        }
    }
}