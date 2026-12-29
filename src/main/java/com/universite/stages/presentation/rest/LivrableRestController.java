package com.universite.stages.presentation.rest;

import com.universite.stages.business.service.LivrableService;
import com.universite.stages.business.service.NotificationService;

import com.universite.stages.data.entity.Livrable;
import com.universite.stages.data.entity.Stage;
import com.universite.stages.data.entity.TypeNotification;

import com.universite.stages.presentation.dto.LivrableDTO;
import com.universite.stages.presentation.dto.LivrableRequestDTO;

import com.universite.stages.mapper.LivrableMapper;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LivrableRestController {

    private final LivrableService livrableService;
    private final LivrableMapper livrableMapper;
    private final NotificationService notificationService;


    // 1. Find all deliverables for an internship
    @GetMapping("/stages/{stageId}/livrables")
    @PreAuthorize(
        "@stageAccessService.canAccessStage(#stageId, authentication)"
    )
    public ResponseEntity<List<LivrableDTO>> findAll(
            @PathVariable Long stageId) {

        List<LivrableDTO> deliverables =
                livrableService.findByStageId(stageId)
                        .stream()
                        .map(livrableMapper::toDTO)
                        .toList();

        return ResponseEntity.ok(deliverables);
    }


    // 2. Find a deliverable by ID
    @GetMapping("/livrables/{id}")
    @PreAuthorize(
        "@stageAccessService.canAccessLivrable(#id, authentication)"
    )
    public ResponseEntity<LivrableDTO> findById(
            @PathVariable Long id) {

        Livrable deliverable = livrableService.findById(id);

        return ResponseEntity.ok(
                livrableMapper.toDTO(deliverable)
        );
    }


    // 3. Submit a deliverable and notify the teacher
    @PostMapping("/stages/{stageId}/livrables")
    @PreAuthorize(
        "@stageAccessService.isStudentOwner(#stageId, authentication)"
    )
    @Transactional
    public ResponseEntity<LivrableDTO> create(
            @PathVariable Long stageId,
            @Valid @RequestBody LivrableRequestDTO request) {

        // Convert request to entity
        Livrable deliverable =
                livrableMapper.toEntity(request);

        // Save deliverable
        Livrable saved = livrableService.deposerLivrable(
                stageId,
                deliverable
        );

        // Get the associated internship
        Stage stage = saved.getStage();

        // Notify the assigned teacher
        if (stage.getEtudiant().getEncadrant() != null) {

            notificationService.create(

                    stage.getEtudiant()
                            .getEncadrant()
                            .getId(),

                    "Nouveau livrable",

                    stage.getEtudiant().getPrenom()
                            + " "
                            + stage.getEtudiant().getNom()
                            + " a déposé un nouveau livrable : "
                            + saved.getNom(),

                    TypeNotification.DELIVERABLE_ADDED,

                    "/enseignant/stages"
            );
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(livrableMapper.toDTO(saved));
    }


    // 4. Delete a deliverable
    @DeleteMapping("/livrables/{id}")
    @PreAuthorize(
        "@stageAccessService.canDeleteLivrable(#id, authentication)"
    )
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        livrableService.supprimerLivrable(id);

        return ResponseEntity.noContent().build();
    }
}