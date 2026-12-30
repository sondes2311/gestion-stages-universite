package com.universite.stages.presentation.rest;

import com.universite.stages.business.service.StageService;
import com.universite.stages.business.service.EtudiantService;
import com.universite.stages.business.service.EntrepriseService;
import com.universite.stages.business.service.NotificationService;

import com.universite.stages.data.entity.Stage;
import com.universite.stages.data.entity.Etudiant;
import com.universite.stages.data.entity.Entreprise;
import com.universite.stages.data.entity.TypeNotification;

import com.universite.stages.presentation.dto.StageDTO;
import com.universite.stages.presentation.dto.StageRequestDTO;
import com.universite.stages.presentation.dto.AvancementRequestDTO;

import com.universite.stages.mapper.StageMapper;
import com.universite.stages.exception.BusinessException;
import com.universite.stages.security.StageAccessService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/stages")
@RequiredArgsConstructor
public class StageRestController {

    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EntrepriseService entrepriseService;
    private final StageMapper stageMapper;
    private final StageAccessService stageAccessService;
    private final NotificationService notificationService;


    // 1. List internships accessible to the current user
    @GetMapping
    @PreAuthorize(
        "hasAnyRole('ADMIN', 'ENSEIGNANT', 'ETUDIANT')"
    )
    public ResponseEntity<List<StageDTO>> findAll(
            Authentication authentication) {

        List<StageDTO> internships = stageService.findAll()
                .stream()
                .filter(stage ->
                        stageAccessService.canAccessStage(
                                stage.getId(),
                                authentication
                        )
                )
                .map(stageMapper::toDTO)
                .toList();

        return ResponseEntity.ok(internships);
    }


    // 2. Find an internship by ID
    @GetMapping("/{id}")
    @PreAuthorize(
        "@stageAccessService.canAccessStage(#id, authentication)"
    )
    public ResponseEntity<StageDTO> findById(
            @PathVariable Long id) {

        Stage stage = stageService.findById(id);

        return ResponseEntity.ok(
                stageMapper.toDTO(stage)
        );
    }


    // 3. Create an internship and notify the student
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ResponseEntity<StageDTO> create(
            @Valid @RequestBody StageRequestDTO request) {

        Etudiant student = etudiantService.findById(
                request.getEtudiantId()
        );

        Entreprise company = entrepriseService.findById(
                request.getEntrepriseId()
        );

        if (student.getStage() != null) {

            throw new BusinessException(
                    "This student already has an internship."
            );
        }

        Stage stage = stageMapper.toEntity(
                request,
                student,
                company
        );

        Stage saved = stageService.save(stage);

        // Notify the student
        notificationService.create(
                saved.getEtudiant().getId(),

                "Nouveau stage",

                "Votre stage a été enregistré : "
                        + saved.getSujet(),

                TypeNotification.INTERNSHIP_CREATED,

                "/etudiant/mon-stage"
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(stageMapper.toDTO(saved));
    }


    // 4. Update an internship
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StageDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody StageRequestDTO request) {

        Stage stage = stageService.findById(id);

        Etudiant student = etudiantService.findById(
                request.getEtudiantId()
        );

        Entreprise company = entrepriseService.findById(
                request.getEntrepriseId()
        );

        if (student.getStage() != null
                && !Objects.equals(
                        student.getStage().getId(), id)) {

            throw new BusinessException(
                    "This student already has another internship."
            );
        }

        stageMapper.updateEntity(
                stage,
                request,
                student,
                company
        );

        Stage updated = stageService.save(stage);

        return ResponseEntity.ok(
                stageMapper.toDTO(updated)
        );
    }


    // 5. Declare internship progress and notify the teacher
    @PutMapping("/{id}/avancement")
    @PreAuthorize(
        "@stageAccessService.isStudentOwner(#id, authentication)"
    )
    @Transactional
    public ResponseEntity<StageDTO> declarerAvancement(
            @PathVariable Long id,
            @Valid @RequestBody AvancementRequestDTO request) {

        // Get previous progress
        Stage previousStage = stageService.findById(id);

        int previousProgress =
                previousStage.getPourcentageAvancement();

        // Update internship progress
        stageService.declarerAvancement(
                id,
                request.getPourcentage()
        );

        Stage stage = stageService.findById(id);

        // Notify only when progress has changed
        if (stage.getEtudiant().getEncadrant() != null
                && previousProgress
                   != stage.getPourcentageAvancement()) {

            String studentName =
                    stage.getEtudiant().getPrenom()
                    + " "
                    + stage.getEtudiant().getNom();

            int progress =
                    stage.getPourcentageAvancement();

            String title = progress == 100
                    ? "Stage prêt pour validation"
                    : "Avancement actualisé";

            String message = studentName
                    + " a déclaré un avancement de "
                    + progress
                    + " %.";

            if (progress == 100) {

                message += " Le stage peut maintenant être validé.";
            }

            notificationService.create(

                    stage.getEtudiant()
                            .getEncadrant()
                            .getId(),

                    title,

                    message,

                    TypeNotification.PROGRESS_UPDATED,

                    "/enseignant/stages"
            );
        }

        return ResponseEntity.ok(
                stageMapper.toDTO(stage)
        );
    }


    // 6. Validate the internship and notify the student
    @PutMapping("/{id}/validation")
    @PreAuthorize(
        "@stageAccessService.isAssignedTeacher(#id, authentication)"
    )
    @Transactional
    public ResponseEntity<StageDTO> validerEtape(
            @PathVariable Long id) {

        Stage previousStage = stageService.findById(id);

        boolean alreadyValidated =
                "VALIDE".equals(
                        previousStage.getStatut().name()
                );

        // Validate the internship
        stageService.validerEtape(id);

        Stage stage = stageService.findById(id);

        // Notify only when the internship becomes validated
        if (!alreadyValidated
                && "VALIDE".equals(stage.getStatut().name())) {

            notificationService.create(

                    stage.getEtudiant().getId(),

                    "Stage validé",

                    "Félicitations ! Votre encadrant "
                            + "a validé votre stage.",

                    TypeNotification.INTERNSHIP_VALIDATED,

                    "/etudiant/mon-stage"
            );
        }

        return ResponseEntity.ok(
                stageMapper.toDTO(stage)
        );
    }
}