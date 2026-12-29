package com.universite.stages.presentation.rest;

import com.universite.stages.business.service.StageService;
import com.universite.stages.business.service.NotificationService;

import com.universite.stages.data.entity.Observation;
import com.universite.stages.data.entity.Stage;
import com.universite.stages.data.entity.TypeNotification;

import com.universite.stages.presentation.dto.ObservationDTO;
import com.universite.stages.presentation.dto.ObservationRequestDTO;

import com.universite.stages.mapper.ObservationMapper;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stages/{stageId}/observations")
@RequiredArgsConstructor
public class ObservationRestController {

    private final StageService stageService;
    private final ObservationMapper observationMapper;
    private final NotificationService notificationService;


    // 1. Find all observations for an internship
    @GetMapping
    @PreAuthorize(
        "@stageAccessService.canAccessStage(#stageId, authentication)"
    )
    public ResponseEntity<List<ObservationDTO>> findAll(
            @PathVariable Long stageId) {

        List<ObservationDTO> observations =
                stageService.getObservations(stageId)
                        .stream()
                        .map(observationMapper::toDTO)
                        .toList();

        return ResponseEntity.ok(observations);
    }


    // 2. Create an observation and notify the student
    @PostMapping
    @PreAuthorize(
        "@stageAccessService.isAssignedTeacher(#stageId, authentication)"
    )
    @Transactional
    public ResponseEntity<ObservationDTO> create(
            @PathVariable Long stageId,
            @Valid @RequestBody ObservationRequestDTO request) {

        // Find the internship
        Stage stage = stageService.findById(stageId);

        // Create the observation
        Observation observation =
                observationMapper.toEntity(request);

        // Save the observation
        stageService.ajouterObservation(
                stageId,
                observation
        );

        // Notify the student
        notificationService.create(
                stage.getEtudiant().getId(),
                "Nouvelle observation",
                "Votre encadrant a ajouté une observation "
                        + "concernant votre stage : "
                        + observation.getContenu(),
                TypeNotification.OBSERVATION_ADDED,
                "/etudiant/observations"
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(observationMapper.toDTO(observation));
    }
}