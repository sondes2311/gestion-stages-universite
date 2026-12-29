
package com.universite.stages.presentation.mvc;

import com.universite.stages.business.service.EnseignantService;
import com.universite.stages.business.service.LivrableService;
import com.universite.stages.business.service.ReunionService;
import com.universite.stages.business.service.StageService;
import com.universite.stages.data.entity.Enseignant;
import com.universite.stages.data.entity.Etudiant;
import com.universite.stages.data.entity.Observation;
import com.universite.stages.data.entity.Reunion;
import com.universite.stages.data.entity.Stage;
import com.universite.stages.data.repository.ReunionRepository;

import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/espace-enseignant")
public class EspaceEnseignantController {

    private final EnseignantService enseignantService;
    private final StageService stageService;
    private final LivrableService livrableService;
    private final ReunionService reunionService;
    private final ReunionRepository reunionRepository;

    public EspaceEnseignantController(
            EnseignantService enseignantService,
            StageService stageService,
            LivrableService livrableService,
            ReunionService reunionService,
            ReunionRepository reunionRepository) {

        this.enseignantService = enseignantService;
        this.stageService = stageService;
        this.livrableService = livrableService;
        this.reunionService = reunionService;
        this.reunionRepository = reunionRepository;
    }

    // Retrouver l'enseignant connecté grâce à son email
    private Enseignant trouverEnseignantConnecte(Principal principal) {

        return enseignantService.findAll().stream()
                .filter(e -> principal.getName().equals(e.getEmail()))
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "Aucun compte enseignant associé à cet utilisateur."
                        ));
    }

    // Vérifier que l'enseignant demandé est bien l'enseignant connecté
    private Enseignant verifierEnseignant(
            Long enseignantId,
            Principal principal) {

        Enseignant enseignant = trouverEnseignantConnecte(principal);

        if (!enseignant.getId().equals(enseignantId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Vous ne pouvez pas accéder à l'espace d'un autre enseignant."
            );
        }

        return enseignant;
    }

    // Vérifier l'identité de l'enseignant ET l'affectation de l'étudiant
    private Etudiant verifierAffectation(
            Long enseignantId,
            Long etudiantId,
            Principal principal) {

        verifierEnseignant(enseignantId, principal);

        return enseignantService.getEtudiantsAffectes(enseignantId)
                .stream()
                .filter(e -> e.getId().equals(etudiantId))
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "Cet étudiant n'est pas affecté à cet enseignant."
                        ));
    }

    // Accéder directement à l'espace de l'enseignant connecté
    @GetMapping
    public String choix(Principal principal) {

        Enseignant enseignant = trouverEnseignantConnecte(principal);

        return "redirect:/espace-enseignant/"
                + enseignant.getId() + "/etudiants";
    }

    // Consulter uniquement les étudiants affectés à l'enseignant connecté
    @GetMapping("/{id}/etudiants")
    public String etudiants(
            @PathVariable Long id,
            Principal principal,
            Model model) {

        Enseignant enseignant = verifierEnseignant(id, principal);

        List<Etudiant> etudiants =
                enseignantService.getEtudiantsAffectes(id);

        model.addAttribute("enseignant", enseignant);
        model.addAttribute("etudiants", etudiants);

        return "espace-enseignant/etudiants";
    }

    // Consulter le suivi d'un étudiant affecté
    @GetMapping("/{enseignantId}/suivi/{etudiantId}")
    public String suivi(
            @PathVariable Long enseignantId,
            @PathVariable Long etudiantId,
            Principal principal,
            Model model) {

        Enseignant enseignant =
                verifierEnseignant(enseignantId, principal);

        Etudiant etudiant =
                verifierAffectation(enseignantId, etudiantId, principal);

        Stage stage = etudiant.getStage();

        model.addAttribute("enseignant", enseignant);
        model.addAttribute("etudiant", etudiant);
        model.addAttribute("stage", stage);

        if (stage != null) {

            model.addAttribute(
                    "observations",
                    stageService.getObservations(stage.getId())
            );

            model.addAttribute(
                    "livrables",
                    livrableService.findByStageId(stage.getId())
            );

            model.addAttribute(
                    "reunions",
                    reunionService.findByStageId(stage.getId())
            );

        } else {

            model.addAttribute("observations", Collections.emptyList());
            model.addAttribute("livrables", Collections.emptyList());
            model.addAttribute("reunions", Collections.emptyList());
        }

        model.addAttribute("nouvelleObservation", new Observation());

        return "espace-enseignant/suivi";
    }

    // Ajouter une observation
    @PostMapping("/{enseignantId}/suivi/{etudiantId}/observation")
    public String ajouterObservation(
            @PathVariable Long enseignantId,
            @PathVariable Long etudiantId,
            @RequestParam String contenu,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        // Vérification effectuée AVANT le try pour ne pas masquer le 403
        Etudiant etudiant =
                verifierAffectation(enseignantId, etudiantId, principal);

        try {

            if (etudiant.getStage() == null) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "Cet étudiant ne possède aucun stage."
                );
                return redirectionSuivi(enseignantId, etudiantId);
            }

            if (contenu == null || contenu.isBlank()) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "Le contenu de l'observation est obligatoire."
                );
                return redirectionSuivi(enseignantId, etudiantId);
            }

            Observation observation = new Observation();
            observation.setContenu(contenu.trim());

            stageService.ajouterObservation(
                    etudiant.getStage().getId(),
                    observation
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Observation ajoutée avec succès."
            );

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Erreur : " + e.getMessage()
            );
        }

        return redirectionSuivi(enseignantId, etudiantId);
    }

    // Planifier une réunion
    @PostMapping("/{enseignantId}/suivi/{etudiantId}/reunion")
    public String planifierReunion(
            @PathVariable Long enseignantId,
            @PathVariable Long etudiantId,
            @RequestParam String titre,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime dateHeure,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Etudiant etudiant =
                verifierAffectation(enseignantId, etudiantId, principal);

        try {

            if (etudiant.getStage() == null) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "Cet étudiant ne possède aucun stage."
                );
                return redirectionSuivi(enseignantId, etudiantId);
            }

            if (titre == null || titre.isBlank()) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "Le titre de la réunion est obligatoire."
                );
                return redirectionSuivi(enseignantId, etudiantId);
            }

            if (dateHeure == null
                    || !dateHeure.isAfter(LocalDateTime.now())) {
                redirectAttributes.addFlashAttribute(
                        "error",
                        "La date de la réunion doit être dans le futur."
                );
                return redirectionSuivi(enseignantId, etudiantId);
            }

            Reunion reunion = new Reunion();
            reunion.setTitre(titre.trim());
            reunion.setDateHeure(dateHeure);
            reunion.setStage(etudiant.getStage());

            reunionService.planifierReunion(reunion);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Réunion planifiée avec succès."
            );

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Erreur lors de la planification : " + e.getMessage()
            );
        }

        return redirectionSuivi(enseignantId, etudiantId);
    }

    // Modifier une réunion
    @PostMapping("/{enseignantId}/suivi/{etudiantId}/reunion/{reunionId}/modifier")
    public String modifierReunion(
            @PathVariable Long enseignantId,
            @PathVariable Long etudiantId,
            @PathVariable Long reunionId,
            @RequestParam String titre,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime dateHeure,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Etudiant etudiant =
                verifierAffectation(enseignantId, etudiantId, principal);

        try {

            Reunion reunion = reunionRepository.findById(reunionId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Réunion introuvable."));

            if (etudiant.getStage() == null
                    || reunion.getStage() == null
                    || !reunion.getStage().getId()
                            .equals(etudiant.getStage().getId())) {

                throw new IllegalArgumentException(
                        "Cette réunion n'appartient pas au stage de l'étudiant."
                );
            }

            if (titre == null || titre.isBlank()) {
                throw new IllegalArgumentException(
                        "Le titre de la réunion est obligatoire."
                );
            }

            if (dateHeure == null
                    || !dateHeure.isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException(
                        "La date de la réunion doit être dans le futur."
                );
            }

            reunion.setTitre(titre.trim());
            reunion.setDateHeure(dateHeure);

            reunionRepository.save(reunion);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Réunion modifiée avec succès."
            );

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return redirectionSuivi(enseignantId, etudiantId);
    }

    // Annuler une réunion
    @PostMapping("/{enseignantId}/suivi/{etudiantId}/reunion/{reunionId}/annuler")
    public String annulerReunion(
            @PathVariable Long enseignantId,
            @PathVariable Long etudiantId,
            @PathVariable Long reunionId,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Etudiant etudiant =
                verifierAffectation(enseignantId, etudiantId, principal);

        try {

            Reunion reunion = reunionRepository.findById(reunionId)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Réunion introuvable."));

            if (etudiant.getStage() == null
                    || reunion.getStage() == null
                    || !reunion.getStage().getId()
                            .equals(etudiant.getStage().getId())) {

                throw new IllegalArgumentException(
                        "Cette réunion n'appartient pas au stage de l'étudiant."
                );
            }

            reunionService.annulerReunion(reunionId);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Réunion annulée avec succès."
            );

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return redirectionSuivi(enseignantId, etudiantId);
    }

    // Ajouter une recommandation
    @PostMapping("/{enseignantId}/suivi/{etudiantId}/recommandation")
    public String ajouterRecommandation(
            @PathVariable Long enseignantId,
            @PathVariable Long etudiantId,
            @RequestParam String contenu,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Etudiant etudiant =
                verifierAffectation(enseignantId, etudiantId, principal);

        try {

            if (etudiant.getStage() == null) {
                throw new IllegalArgumentException(
                        "Cet étudiant ne possède aucun stage."
                );
            }

            if (contenu == null || contenu.isBlank()) {
                throw new IllegalArgumentException(
                        "Le contenu de la recommandation est obligatoire."
                );
            }

            Observation recommandation = new Observation();
            recommandation.setContenu(
                    "[Recommandation] " + contenu.trim()
            );

            stageService.ajouterObservation(
                    etudiant.getStage().getId(),
                    recommandation
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Recommandation ajoutée avec succès."
            );

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return redirectionSuivi(enseignantId, etudiantId);
    }

    // Enregistrer une étape de progression
    @PostMapping("/{enseignantId}/suivi/{etudiantId}/etape")
    public String validerEtape(
            @PathVariable Long enseignantId,
            @PathVariable Long etudiantId,
            @RequestParam int pourcentage,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Etudiant etudiant =
                verifierAffectation(enseignantId, etudiantId, principal);

        try {

            if (etudiant.getStage() == null) {
                throw new IllegalArgumentException(
                        "Cet étudiant ne possède aucun stage."
                );
            }

            if (pourcentage < 0 || pourcentage > 100) {
                throw new IllegalArgumentException(
                        "Le pourcentage doit être compris entre 0 et 100."
                );
            }

            stageService.declarerAvancement(
                    etudiant.getStage().getId(),
                    pourcentage
            );

            if (pourcentage == 100) {
                stageService.validerEtape(etudiant.getStage().getId());
            }

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Étape de progression enregistrée."
            );

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return redirectionSuivi(enseignantId, etudiantId);
    }

    // Construire l'URL de retour vers le suivi
    private String redirectionSuivi(
            Long enseignantId,
            Long etudiantId) {

        return "redirect:/espace-enseignant/"
                + enseignantId + "/suivi/" + etudiantId;
    }
}
