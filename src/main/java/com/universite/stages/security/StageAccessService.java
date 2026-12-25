package com.universite.stages.security;

import com.universite.stages.business.service.StageService;
import com.universite.stages.business.service.LivrableService;

import com.universite.stages.data.entity.Role;
import com.universite.stages.data.entity.Stage;
import com.universite.stages.data.entity.Etudiant;
import com.universite.stages.data.entity.Utilisateur;
import com.universite.stages.data.entity.Reunion;
import com.universite.stages.data.entity.Livrable;

import com.universite.stages.data.repository.UtilisateurRepository;
import com.universite.stages.data.repository.ReunionRepository;

import com.universite.stages.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service("stageAccessService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StageAccessService {

    private final UtilisateurRepository utilisateurRepository;
    private final StageService stageService;
    private final ReunionRepository reunionRepository;
    private final LivrableService livrableService;


    // 1. Check whether a user can view an internship
    public boolean canAccessStage(
            Long stageId,
            Authentication authentication) {

        if (stageId == null || !isAuthenticated(authentication)) {
            return false;
        }

        Utilisateur utilisateur = utilisateurRepository
                .findByEmail(authentication.getName())
                .orElse(null);

        if (utilisateur == null
                || utilisateur.getRole() == null
                || !hasRole(authentication, utilisateur.getRole())) {

            return false;
        }

        Stage stage = stageService.findById(stageId);

        // ADMIN: access to all internships
        if (utilisateur.getRole() == Role.ADMIN) {
            return true;
        }

        Etudiant etudiant = stage.getEtudiant();

        if (etudiant == null) {
            return false;
        }

        // STUDENT: access only to their own internship
        if (utilisateur.getRole() == Role.ETUDIANT) {

            return Objects.equals(
                    etudiant.getId(),
                    utilisateur.getId()
            );
        }

        // TEACHER: access to internships of their supervised students
        if (utilisateur.getRole() == Role.ENSEIGNANT) {

            return etudiant.getEncadrant() != null
                    && Objects.equals(
                        etudiant.getEncadrant().getId(),
                        utilisateur.getId()
                    );
        }

        return false;
    }


    // 2. Check whether the student owns the internship
    public boolean isStudentOwner(
            Long stageId,
            Authentication authentication) {

        return hasRole(authentication, Role.ETUDIANT)
                && canAccessStage(stageId, authentication);
    }


    // 3. Check whether the teacher supervises the internship
    public boolean isAssignedTeacher(
            Long stageId,
            Authentication authentication) {

        return hasRole(authentication, Role.ENSEIGNANT)
                && canAccessStage(stageId, authentication);
    }


    // 4. Check whether the teacher can cancel a meeting
    public boolean canDeleteReunion(
            Long reunionId,
            Authentication authentication) {

        if (reunionId == null
                || !hasRole(authentication, Role.ENSEIGNANT)) {

            return false;
        }

        Reunion reunion = reunionRepository
                .findById(reunionId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Meeting not found"
                    )
                );

        if (reunion.getStage() == null) {
            return false;
        }

        return isAssignedTeacher(
                reunion.getStage().getId(),
                authentication
        );
    }


    // 5. Check the right to view a deliverable
    public boolean canAccessLivrable(
            Long livrableId,
            Authentication authentication) {

        if (livrableId == null
                || !isAuthenticated(authentication)) {

            return false;
        }

        Livrable livrable = livrableService.findById(
                livrableId
        );

        if (livrable.getStage() == null) {
            return false;
        }

        return canAccessStage(
                livrable.getStage().getId(),
                authentication
        );
    }


    // 6. Check whether the student can delete a deliverable
    public boolean canDeleteLivrable(
            Long livrableId,
            Authentication authentication) {

        if (livrableId == null
                || !hasRole(authentication, Role.ETUDIANT)) {

            return false;
        }

        Livrable livrable = livrableService.findById(
                livrableId
        );

        if (livrable.getStage() == null) {
            return false;
        }

        return isStudentOwner(
                livrable.getStage().getId(),
                authentication
        );
    }


    // Utility: check authentication status
    private boolean isAuthenticated(
            Authentication authentication) {

        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication
                    instanceof AnonymousAuthenticationToken);
    }


    // Utility: check user role
    private boolean hasRole(
            Authentication authentication,
            Role role) {

        return isAuthenticated(authentication)
                && authentication.getAuthorities()
                    .stream()
                    .anyMatch(authority ->
                        authority.getAuthority()
                            .equals("ROLE_" + role.name())
                    );
    }
}
