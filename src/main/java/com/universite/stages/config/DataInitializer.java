package com.universite.stages.config;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.universite.stages.data.entity.Enseignant;
import com.universite.stages.data.entity.Entreprise;
import com.universite.stages.data.entity.Etudiant;
import com.universite.stages.data.entity.Role;
import com.universite.stages.data.entity.Stage;
import com.universite.stages.data.entity.StatutStage;
import com.universite.stages.data.entity.Utilisateur;
import com.universite.stages.data.repository.EnseignantRepository;
import com.universite.stages.data.repository.EntrepriseRepository;
import com.universite.stages.data.repository.EtudiantRepository;
import com.universite.stages.data.repository.StageRepository;
import com.universite.stages.data.repository.UtilisateurRepository;

import lombok.RequiredArgsConstructor;

@Component
@Profile("dev")
@Order(1)
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepo;
    private final EtudiantRepository etudiantRepo;
    private final EnseignantRepository enseignantRepo;
    private final EntrepriseRepository entrepriseRepo;
    private final StageRepository stageRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        // 1. Administrateur
        Utilisateur admin = utilisateurRepo.findByEmail("admin@univ.fr")
                .orElseGet(() -> {
                    Utilisateur u = new Utilisateur();
                    u.setNom("Administrateur");
                    u.setPrenom("Systeme");
                    u.setEmail("admin@univ.fr");
                    u.setRole(Role.ADMIN);
                    return u;
                });

        admin.setRole(Role.ADMIN);
        if (admin.getMotDePasse() == null
                || admin.getMotDePasse().isBlank()) {
            admin.setMotDePasse(passwordEncoder.encode("Admin123!"));
        }
        utilisateurRepo.save(admin);

        // 2. Enseignant
        Enseignant ens = enseignantRepo.findAll().stream()
                .filter(e -> e.getEmail().equalsIgnoreCase(
                        "jean.dupont@univ.fr"))
                .findFirst()
                .orElseGet(() -> {
                    Enseignant e = new Enseignant();
                    e.setNom("Dupont");
                    e.setPrenom("Jean");
                    e.setEmail("jean.dupont@univ.fr");
                    e.setRole(Role.ENSEIGNANT);
                    return e;
                });

        ens.setRole(Role.ENSEIGNANT);
        if (ens.getMotDePasse() == null
                || ens.getMotDePasse().isBlank()) {
            ens.setMotDePasse(passwordEncoder.encode("Enseignant123!"));
        }
        enseignantRepo.save(ens);

        // 3. Etudiant
        Etudiant etu = etudiantRepo.findAll().stream()
                .filter(e -> e.getEmail().equalsIgnoreCase(
                        "alice.martin@etu.fr"))
                .findFirst()
                .orElseGet(() -> {
                    Etudiant e = new Etudiant();
                    e.setNom("Martin");
                    e.setPrenom("Alice");
                    e.setEmail("alice.martin@etu.fr");
                    e.setRole(Role.ETUDIANT);
                    e.setNumeroEtudiant("ETU2026001");
                    e.setFiliere("Informatique");
                    return e;
                });

        etu.setRole(Role.ETUDIANT);
        if (etu.getMotDePasse() == null
                || etu.getMotDePasse().isBlank()) {
            etu.setMotDePasse(passwordEncoder.encode("Etudiant123!"));
        }
        if (etu.getEncadrant() == null) {
            etu.setEncadrant(ens);
        }
        etudiantRepo.save(etu);

        // 4. Entreprise
        Entreprise ent = entrepriseRepo.findAll().stream()
                .filter(e -> e.getNom().equalsIgnoreCase("TechCorp"))
                .findFirst()
                .orElseGet(() -> {
                    Entreprise e = new Entreprise();
                    e.setNom("TechCorp");
                    e.setAdresse("Tunis");
                    e.setSecteur("Développement Logiciel");
                    return entrepriseRepo.save(e);
                });

        // 5. Stage
        if (etu.getStage() == null) {
            Stage stage = new Stage();
            stage.setSujet(
                    "Développement d'une application Spring Boot");
            stage.setDateDebut(LocalDate.now());
            stage.setDateFin(LocalDate.now().plusMonths(6));
            stage.setStatut(StatutStage.EN_COURS);
            stage.setPourcentageAvancement(10);
            stage.setEtudiant(etu);
            stage.setEntreprise(ent);
            etu.setStage(stage);
            ent.getStages().add(stage);
            stageRepo.save(stage);
        }

        System.out.println("Comptes de test initialisés.");
    }
}