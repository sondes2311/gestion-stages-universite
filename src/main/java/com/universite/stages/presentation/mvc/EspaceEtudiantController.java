
package com.universite.stages.presentation.mvc;

import com.universite.stages.business.service.EtudiantService;
import com.universite.stages.business.service.LivrableService;
import com.universite.stages.business.service.StageService;
import com.universite.stages.data.entity.Etudiant;
import com.universite.stages.data.entity.Livrable;
import com.universite.stages.data.entity.Stage;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/espace-etudiant")
public class EspaceEtudiantController {

    private final EtudiantService etudiantService;
    private final StageService stageService;
    private final LivrableService livrableService;

    public EspaceEtudiantController(
            EtudiantService etudiantService,
            StageService stageService,
            LivrableService livrableService) {
        this.etudiantService = etudiantService;
        this.stageService = stageService;
        this.livrableService = livrableService;
    }

    // Retrouver l'étudiant connecté grâce à son email
    private Etudiant trouverEtudiantConnecte(Principal principal) {

        return etudiantService.findAll().stream()
                .filter(e -> e.getEmail().equals(principal.getName()))
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "Aucun compte étudiant associé à cet utilisateur."
                        ));
    }

    // Vérifier que l'étudiant demande uniquement ses propres données
    private Etudiant verifierProprietaire(Long id, Principal principal) {

        Etudiant etudiant = trouverEtudiantConnecte(principal);

        if (!etudiant.getId().equals(id)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Vous ne pouvez pas accéder aux données d'un autre étudiant."
            );
        }

        return etudiant;
    }

    // Rediriger directement vers l'espace de l'étudiant connecté
    @GetMapping
    public String choix(Principal principal) {

        Etudiant etudiant = trouverEtudiantConnecte(principal);

        return "redirect:/espace-etudiant/" + etudiant.getId();
    }

    // Afficher uniquement l'espace de l'étudiant connecté
    @GetMapping("/{id}")
    public String espace(
            @PathVariable Long id,
            Principal principal,
            Model model) {

        Etudiant etudiant = verifierProprietaire(id, principal);
        Stage stage = etudiant.getStage();

        model.addAttribute("etudiant", etudiant);
        model.addAttribute("stage", stage);

        if (stage != null) {

            model.addAttribute("observations",
                    stageService.getObservations(stage.getId()));

            List<Livrable> livrables =
                    livrableService.findByStageId(stage.getId());

            model.addAttribute("livrables", livrables);

        } else {

            model.addAttribute("observations", Collections.emptyList());
            model.addAttribute("livrables", Collections.emptyList());
        }

        model.addAttribute("nouveauLivrable", new Livrable());

        return "espace-etudiant/espace";
    }

    // Déclarer l'avancement du stage
    @PostMapping("/{id}/avancement")
    public String declarerAvancement(
            @PathVariable Long id,
            @RequestParam int pourcentage,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Etudiant etudiant = verifierProprietaire(id, principal);

        try {

            if (etudiant.getStage() == null) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "Aucun stage n'est associé à cet étudiant."
                );

                return "redirect:/espace-etudiant/" + id;
            }

            stageService.declarerAvancement(
                    etudiant.getStage().getId(),
                    pourcentage
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Votre avancement a été mis à jour avec succès."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/espace-etudiant/" + id;
    }

    // Déposer un livrable
    @PostMapping("/{id}/livrables/deposer")
    public String deposerLivrable(
            @PathVariable Long id,
            @RequestParam String nom,
            @RequestParam(required = false, defaultValue = "AUTRE") String type,
            @RequestParam String lienUrl,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Etudiant etudiant = verifierProprietaire(id, principal);

        try {

            Stage stage = etudiant.getStage();

            if (stage == null) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "Vous ne possédez aucun stage pour déposer un livrable."
                );

                return "redirect:/espace-etudiant/" + id;
            }

            if (nom.isBlank() || lienUrl.isBlank()) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "Le nom et le lien du livrable sont obligatoires."
                );

                return "redirect:/espace-etudiant/" + id;
            }

            Livrable livrable = new Livrable();

            livrable.setNom(nom.trim());
            livrable.setType(type.trim().toUpperCase());
            livrable.setLienUrl(lienUrl.trim());
            livrable.setDateDepot(LocalDate.now());

            livrableService.deposerLivrable(stage.getId(), livrable);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Le livrable a été déposé avec succès."
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Erreur lors du dépôt du livrable : " + e.getMessage()
            );
        }

        return "redirect:/espace-etudiant/" + id;
    }

    // Supprimer uniquement un livrable appartenant à son propre stage
    @PostMapping("/{id}/livrables/{livrableId}/supprimer")
    public String supprimerLivrable(
            @PathVariable Long id,
            @PathVariable Long livrableId,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        Etudiant etudiant = verifierProprietaire(id, principal);

        try {

            Stage stage = etudiant.getStage();

            if (stage == null) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "Aucun stage n'est associé à cet étudiant."
                );

                return "redirect:/espace-etudiant/" + id;
            }

            Livrable livrable = livrableService.findById(livrableId);

            if (livrable.getStage() == null
                    || !livrable.getStage().getId().equals(stage.getId())) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        "Ce livrable n'appartient pas à votre stage."
                );

                return "redirect:/espace-etudiant/" + id;
            }

            livrableService.supprimerLivrable(livrableId);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Le livrable a été supprimé avec succès."
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Erreur lors de la suppression : " + e.getMessage()
            );
        }

        return "redirect:/espace-etudiant/" + id;
    }
}
