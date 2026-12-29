package com.universite.stages.presentation.rest;

import com.universite.stages.data.entity.Utilisateur;
import com.universite.stages.data.repository.UtilisateurRepository;

import com.universite.stages.presentation.dto.LoginRequestDTO;
import com.universite.stages.presentation.dto.JwtResponseDTO;
import com.universite.stages.presentation.dto.UtilisateurConnecteDTO;

import com.universite.stages.security.JwtService;
import com.universite.stages.exception.ResourceNotFoundException;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {

    private final AuthenticationManager authenticationManager;
    private final UtilisateurRepository utilisateurRepository;
    private final JwtService jwtService;


    // Authenticate and generate a JWT token
    @PostMapping("/login")
    public ResponseEntity<JwtResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO request) {

        Authentication authentication;

        try {

            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

        } catch (BadCredentialsException e) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password."
            );
        }

        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found."
                        )
                );

        String token = jwtService.generateAccessToken(utilisateur);

        JwtResponseDTO response = JwtResponseDTO.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenDuration())
                .utilisateur(toDTO(utilisateur))
                .build();

        return ResponseEntity.ok()
                .header("Cache-Control", "no-store")
                .body(response);
    }


    // Retrieve the current authenticated user's information
    @GetMapping("/me")
    public ResponseEntity<UtilisateurConnecteDTO> getCurrentUser(
            Authentication authentication) {

        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found."
                        )
                );

        return ResponseEntity.ok(toDTO(utilisateur));
    }


    // Convert user entity to DTO
    private UtilisateurConnecteDTO toDTO(Utilisateur utilisateur) {

        return UtilisateurConnecteDTO.builder()
                .id(utilisateur.getId())
                .nom(utilisateur.getNom())
                .prenom(utilisateur.getPrenom())
                .email(utilisateur.getEmail())
                .role(utilisateur.getRole())
                .build();
    }
}
