package com.universite.stages.presentation.rest;

import java.util.List;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.universite.stages.business.service.EnseignantService;

import com.universite.stages.data.entity.Enseignant;

import com.universite.stages.presentation.dto.EnseignantDTO;
import com.universite.stages.presentation.dto.EnseignantRequestDTO;
import com.universite.stages.presentation.dto.EtudiantDTO;

import com.universite.stages.mapper.EnseignantMapper;
import com.universite.stages.mapper.EtudiantMapper;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/enseignants")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class EnseignantRestController {

    private final EnseignantService enseignantService;
    private final EnseignantMapper enseignantMapper;
    private final EtudiantMapper etudiantMapper;
    private final PasswordEncoder passwordEncoder;


    // 1. List all teachers
    @GetMapping
    public ResponseEntity<List<EnseignantDTO>> findAll() {

        List<EnseignantDTO> teachers =
                enseignantService.findAll()
                        .stream()
                        .map(enseignantMapper::toDTO)
                        .toList();

        return ResponseEntity.ok(teachers);
    }


    // 2. Find a teacher by ID
    @GetMapping("/{id}")
    public ResponseEntity<EnseignantDTO> findById(
            @PathVariable Long id) {

        Enseignant teacher = enseignantService.findById(id);

        return ResponseEntity.ok(
                enseignantMapper.toDTO(teacher)
        );
    }


    // 3. Create a teacher
    @PostMapping
    public ResponseEntity<EnseignantDTO> create(
            @Valid @RequestBody EnseignantRequestDTO request) {

        if (request.getMotDePasse() == null
                || request.getMotDePasse().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password is required"
            );
        }

        Enseignant teacher =
                enseignantMapper.toEntity(request);

        teacher.setMotDePasse(
                encodePassword(request.getMotDePasse())
        );

        Enseignant saved =
                enseignantService.save(teacher);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(enseignantMapper.toDTO(saved));
    }


    // 4. Update a teacher
    @PutMapping("/{id}")
    public ResponseEntity<EnseignantDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody EnseignantRequestDTO request) {

        Enseignant teacher =
                enseignantService.findById(id);

        enseignantMapper.updateEntity(teacher, request);

        if (request.getMotDePasse() != null
                && !request.getMotDePasse().isBlank()) {

            teacher.setMotDePasse(
                    encodePassword(request.getMotDePasse())
            );
        }

        Enseignant updated =
                enseignantService.save(teacher);

        return ResponseEntity.ok(
                enseignantMapper.toDTO(updated)
        );
    }


    // 5. List supervised students
    @GetMapping("/{id}/etudiants")
    public ResponseEntity<List<EtudiantDTO>> getEtudiantsAffectes(
            @PathVariable Long id) {

        List<EtudiantDTO> students =
                enseignantService.getEtudiantsAffectes(id)
                        .stream()
                        .map(etudiantMapper::toDTO)
                        .toList();

        return ResponseEntity.ok(students);
    }


    // 6. Désactiver un enseignant
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<EnseignantDTO> deactivate(
            @PathVariable Long id) {

        Enseignant teacher = enseignantService.deactivate(id);
        return ResponseEntity.ok(enseignantMapper.toDTO(teacher));
    }


    // 6b. Réactiver un enseignant
    @PatchMapping("/{id}/activate")
    public ResponseEntity<EnseignantDTO> activate(
            @PathVariable Long id) {

        Enseignant teacher = enseignantService.reactivate(id);
        return ResponseEntity.ok(enseignantMapper.toDTO(teacher));
    }


    // Secure password encoding
    private String encodePassword(String password) {

        if (password.getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password exceeds the BCrypt limit"
            );
        }

        return passwordEncoder.encode(password);
    }
}