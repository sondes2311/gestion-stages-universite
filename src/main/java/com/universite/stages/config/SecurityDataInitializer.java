package com.universite.stages.config;

import com.universite.stages.data.entity.Role;
import com.universite.stages.data.entity.Utilisateur;
import com.universite.stages.data.repository.UtilisateurRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
@Order(2)
@RequiredArgsConstructor
public class SecurityDataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;

    private final PasswordEncoder passwordEncoder;

    @Value("${DEV_ADMIN_PASSWORD:}")
    private String adminPassword;

    @Value("${DEV_DEMO_PASSWORD:}")
    private String demoPassword;

    @Override
    @Transactional
    public void run(String... args) {

        // Check environment variables
        if (adminPassword.isBlank() || demoPassword.isBlank()) {

            System.out.println(
                "Account initialization skipped: "
                + "DEV_ADMIN_PASSWORD or "
                + "DEV_DEMO_PASSWORD variables are missing."
            );

            return;
        }

        // Create the administrator account
        initializeAdministrator();

        // Initialize demo passwords
        initializePassword(
                "jean.dupont@univ.fr",
                Role.ENSEIGNANT
        );

        initializePassword(
                "alice.martin@etu.fr",
                Role.ETUDIANT
        );

        System.out.println(
                "Security initialization complete."
        );
    }

    // Create the administrator account if it does not exist
    private void initializeAdministrator() {

        if (!utilisateurRepository.existsByEmail(
                "admin@univ.fr")) {

            Utilisateur admin = new Utilisateur();

            admin.setNom("Administrateur");
            admin.setPrenom("Systeme");
            admin.setEmail("admin@univ.fr");
            admin.setRole(Role.ADMIN);

            admin.setMotDePasse(
                    passwordEncoder.encode(adminPassword)
            );

            utilisateurRepository.save(admin);

            System.out.println(
                    "Administrator account created."
            );
        }
    }

    // Initialize the password only if it is missing
    private void initializePassword(
            String email,
            Role expectedRole) {

        utilisateurRepository.findByEmail(email)
                .ifPresent(utilisateur -> {

                    if (utilisateur.getRole() == expectedRole
                            && (utilisateur.getMotDePasse() == null
                            || utilisateur.getMotDePasse().isBlank())) {

                        utilisateur.setMotDePasse(
                                passwordEncoder.encode(demoPassword)
                        );

                        utilisateurRepository.save(utilisateur);

                        System.out.println(
                            "Password initialized for: "
                            + email
                        );
                    }
                });
    }
}
