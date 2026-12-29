package com.universite.stages.presentation.rest;

import java.util.List;
import java.util.Objects;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.universite.stages.business.service.EtudiantService;
import com.universite.stages.business.service.NotificationService;

import com.universite.stages.data.entity.Etudiant;
import com.universite.stages.data.entity.Enseignant;
import com.universite.stages.data.entity.TypeNotification;

import com.universite.stages.presentation.dto.AffectationRequestDTO;
import com.universite.stages.presentation.dto.EtudiantDTO;
import com.universite.stages.presentation.dto.EtudiantRequestDTO;

import com.universite.stages.mapper.EtudiantMapper;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/etudiants")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class EtudiantRestController {

    private final EtudiantService etudiantService;
    private final EtudiantMapper etudiantMapper;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;


    // 1. List all students
    @GetMapping
    public ResponseEntity<List<EtudiantDTO>> findAll() {

        List<EtudiantDTO> students = etudiantService.findAll()
                .stream()
                .map(etudiantMapper::toDTO)
                .toList();

        return ResponseEntity.ok(students);
    }


    // 2. Find a student by ID
    @GetMapping("/{id}")
    public ResponseEntity<EtudiantDTO> findById(
            @PathVariable Long id) {

        Etudiant student = etudiantService.findById(id);

        return ResponseEntity.ok(
                etudiantMapper.toDTO(student)
        );
    }


    // 3. Create a student
    @PostMapping
    public ResponseEntity<EtudiantDTO> create(
            @Valid @RequestBody EtudiantRequestDTO request) {

        if (request.getMotDePasse() == null
                || request.getMotDePasse().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password is required"
            );
        }

        Etudiant student = etudiantMapper.toEntity(request);

        student.setMotDePasse(
                encodePassword(request.getMotDePasse())
        );

        Etudiant saved = etudiantService.save(student);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(etudiantMapper.toDTO(saved));
    }


    // 4. Update a student
    @PutMapping("/{id}")
    public ResponseEntity<EtudiantDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody EtudiantRequestDTO request) {

        Etudiant student = etudiantService.findById(id);

        etudiantMapper.updateEntity(student, request);

        if (request.getMotDePasse() != null
                && !request.getMotDePasse().isBlank()) {

            student.setMotDePasse(
                    encodePassword(request.getMotDePasse())
            );
        }

        Etudiant updated = etudiantService.save(student);

        return ResponseEntity.ok(
                etudiantMapper.toDTO(updated)
        );
    }


    // 5. Désactiver un étudiant
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<EtudiantDTO> deactivate(
            @PathVariable Long id) {

        Etudiant student = etudiantService.deactivate(id);
        return ResponseEntity.ok(etudiantMapper.toDTO(student));
    }


    // 5b. Réactiver un étudiant
    @PatchMapping("/{id}/activate")
    public ResponseEntity<EtudiantDTO> activate(
            @PathVariable Long id) {

        Etudiant student = etudiantService.reactivate(id);
        return ResponseEntity.ok(etudiantMapper.toDTO(student));
    }


    // 6. Assign a supervising teacher
    @PutMapping("/{id}/enseignant")
    @Transactional
    public ResponseEntity<EtudiantDTO> affecterEnseignant(
            @PathVariable Long id,
            @Valid @RequestBody AffectationRequestDTO request) {

        // Get the current student
        Etudiant previousStudent =
                etudiantService.findById(id);

        // Store the previous teacher ID
        Long previousTeacherId =
                previousStudent.getEncadrant() != null
                        ? previousStudent.getEncadrant().getId()
                        : null;

        // Assign the teacher
        etudiantService.affecterEnseignant(
                id,
                request.getEnseignantId()
        );

        // Get the updated student
        Etudiant student =
                etudiantService.findById(id);

        Enseignant teacher = student.getEncadrant();

        // Notify only when the assignment changes
        if (teacher != null
                && !Objects.equals(
                        previousTeacherId,
                        teacher.getId()
                )) {

            String studentName =
                    student.getPrenom()
                    + " "
                    + student.getNom();

            String teacherName =
                    teacher.getPrenom()
                    + " "
                    + teacher.getNom();

            // Notify the student
            notificationService.create(

                    student.getId(),

                    "Nouvel encadrant",

                    "Un enseignant encadrant vous a été affecté : "
                            + teacherName + ".",

                    TypeNotification.TEACHER_ASSIGNED,

                    "/etudiant/dashboard"
            );

            // Notify the teacher
            notificationService.create(

                    teacher.getId(),

                    "Nouvel étudiant affecté",

                    studentName
                            + " vous a été affecté.",

                    TypeNotification.STUDENT_ASSIGNED,

                    "/enseignant/dashboard"
            );
        }

        return ResponseEntity.ok(
                etudiantMapper.toDTO(student)
        );
    }


    // Encode password using BCrypt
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