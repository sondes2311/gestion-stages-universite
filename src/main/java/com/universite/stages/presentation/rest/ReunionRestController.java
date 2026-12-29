package com.universite.stages.presentation.rest;

import com.universite.stages.business.service.ReunionService;
import com.universite.stages.business.service.StageService;
import com.universite.stages.business.service.NotificationService;

import com.universite.stages.data.entity.Reunion;
import com.universite.stages.data.entity.Stage;
import com.universite.stages.data.entity.TypeNotification;

import com.universite.stages.data.repository.ReunionRepository;

import com.universite.stages.presentation.dto.ReunionDTO;
import com.universite.stages.presentation.dto.ReunionRequestDTO;
import com.universite.stages.mapper.ReunionMapper;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReunionRestController {

    private final ReunionService reunionService;
    private final StageService stageService;
    private final ReunionMapper reunionMapper;
    private final NotificationService notificationService;
    private final ReunionRepository reunionRepository;


    // 1. Find all meetings for an internship
    @GetMapping("/stages/{stageId}/reunions")
    @PreAuthorize(
        "@stageAccessService.canAccessStage(#stageId, authentication)"
    )
    public ResponseEntity<List<ReunionDTO>> findAll(
            @PathVariable Long stageId) {

        List<ReunionDTO> meetings =
                reunionService.findByStageId(stageId)
                        .stream()
                        .map(reunionMapper::toDTO)
                        .toList();

        return ResponseEntity.ok(meetings);
    }


    // 2. Schedule a meeting and notify the student
    @PostMapping("/stages/{stageId}/reunions")
    @PreAuthorize(
        "@stageAccessService.isAssignedTeacher(#stageId, authentication)"
    )
    @Transactional
    public ResponseEntity<ReunionDTO> create(
            @PathVariable Long stageId,
            @Valid @RequestBody ReunionRequestDTO request) {

        Stage stage = stageService.findById(stageId);

        Reunion meeting = reunionMapper.toEntity(
                request,
                stage
        );

        Reunion saved =
                reunionService.planifierReunion(meeting);

        // Notify the student
        notificationService.create(
                stage.getEtudiant().getId(),

                "Nouvelle réunion",

                "Votre encadrant a programmé une réunion : "
                        + saved.getTitre(),

                TypeNotification.MEETING_CREATED,

                "/etudiant/reunions"
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(reunionMapper.toDTO(saved));
    }


    // 3. Cancel a meeting and notify the student
    @DeleteMapping("/reunions/{id}")
    @PreAuthorize(
        "@stageAccessService.canDeleteReunion(#id, authentication)"
    )
    @Transactional
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        // Find the meeting before deletion
        Reunion meeting = reunionRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Réunion introuvable."
                        )
                );

        // Store student ID and meeting title
        Long studentId = meeting.getStage()
                .getEtudiant()
                .getId();

        String meetingTitle = meeting.getTitre();

        // Cancel the meeting
        reunionService.annulerReunion(id);

        // Notify the student
        notificationService.create(
                studentId,

                "Réunion annulée",

                "Votre encadrant a annulé la réunion : "
                        + meetingTitle,

                TypeNotification.MEETING_DELETED,

                "/etudiant/reunions"
        );

        return ResponseEntity.noContent().build();
    }
}