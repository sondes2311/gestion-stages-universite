package com.universite.stages.security;

import com.universite.stages.data.entity.Utilisateur;
import com.universite.stages.data.repository.UtilisateurRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomUserDetailsService
        implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        Utilisateur utilisateur =
                utilisateurRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new UsernameNotFoundException(
                                        "Identifiants invalides"
                                )
                        );

        // Verifier que le compte est utilisable
        if (utilisateur.getMotDePasse() == null
                || utilisateur.getMotDePasse().isBlank()
                || utilisateur.getRole() == null) {

            throw new UsernameNotFoundException(
                    "Identifiants invalides"
            );
        }

        // Bloquer les comptes désactivés
        if (!utilisateur.isActif()) {
            throw new UsernameNotFoundException(
                    "Ce compte a été désactivé"
            );
        }

        return User.builder()
                .username(utilisateur.getEmail())
                .password(utilisateur.getMotDePasse())
                .roles(utilisateur.getRole().name())
                .build();
    }
}