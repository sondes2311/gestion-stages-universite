package com.universite.stages.presentation.rest;

import com.universite.stages.business.service.EntrepriseService;
import com.universite.stages.data.entity.Entreprise;
import com.universite.stages.presentation.dto.EntrepriseDTO;
import com.universite.stages.presentation.dto.EntrepriseRequestDTO;
import com.universite.stages.mapper.EntrepriseMapper;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/entreprises")
@RequiredArgsConstructor
public class EntrepriseRestController {

    private final EntrepriseService entrepriseService;
    private final EntrepriseMapper entrepriseMapper;

    // 1. Lister toutes les entreprises
    @GetMapping
    public ResponseEntity<List<EntrepriseDTO>> findAll() {

        List<EntrepriseDTO> entreprises =
                entrepriseService.findAll()
                        .stream()
                        .map(entrepriseMapper::toDTO)
                        .toList();

        return ResponseEntity.ok(entreprises);
    }

    // 2. Rechercher une entreprise par ID
    @GetMapping("/{id}")
    public ResponseEntity<EntrepriseDTO> findById(
            @PathVariable Long id) {

        Entreprise entreprise =
                entrepriseService.findById(id);

        return ResponseEntity.ok(
                entrepriseMapper.toDTO(entreprise)
        );
    }

    // 3. Ajouter une entreprise
    @PostMapping
    public ResponseEntity<EntrepriseDTO> create(
            @Valid @RequestBody EntrepriseRequestDTO request) {

        Entreprise entreprise =
                entrepriseMapper.toEntity(request);

        Entreprise saved =
                entrepriseService.save(entreprise);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(entrepriseMapper.toDTO(saved));
    }

    // 4. Modifier une entreprise
    @PutMapping("/{id}")
    public ResponseEntity<EntrepriseDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody EntrepriseRequestDTO request) {

        Entreprise entreprise =
                entrepriseService.findById(id);

        entrepriseMapper.updateEntity(entreprise, request);

        Entreprise updated =
                entrepriseService.save(entreprise);

        return ResponseEntity.ok(
                entrepriseMapper.toDTO(updated)
        );
    }

    // 5. Supprimer une entreprise
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        entrepriseService.delete(id);

        return ResponseEntity.noContent().build();
    }
}