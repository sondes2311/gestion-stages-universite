
package com.universite.stages.controller.mvc;

import com.universite.stages.business.service.EnseignantService;
import com.universite.stages.business.service.EntrepriseService;
import com.universite.stages.business.service.EtudiantService;
import com.universite.stages.business.service.StageService;
import com.universite.stages.data.entity.Stage;
import com.universite.stages.exception.BusinessException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/stages")
public class StageController {

    private final StageService stageService;
    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;

    public StageController(
            StageService stageService,
            EtudiantService etudiantService,
            EnseignantService enseignantService,
            EntrepriseService entrepriseService) {
        this.stageService = stageService;
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
        this.entrepriseService = entrepriseService;
    }

    @GetMapping("/tableau-de-bord")
    public String tableauDeBord(Model model) {
        List<Stage> stages = stageService.findAll();
        double avancementMoyen = stages.isEmpty()
                ? 0
                : stages.stream().mapToInt(Stage::getPourcentageAvancement).average().orElse(0);
        long stagesComplets = stages.stream()
                .filter(stage -> stage.getPourcentageAvancement() >= 100)
                .count();

        model.addAttribute("nombreEtudiants", etudiantService.findAll().size());
        model.addAttribute("nombreEnseignants", enseignantService.findAll().size());
        model.addAttribute("nombreEntreprises", entrepriseService.findAll().size());
        model.addAttribute("nombreStages", stages.size());
        model.addAttribute("avancementMoyen", Math.round(avancementMoyen));
        model.addAttribute("stagesComplets", stagesComplets);
        model.addAttribute("stages", stages);
        return "stages/tableau-de-bord";
    }

    // Liste des stages avec recherche et pagination
    @GetMapping
    public String liste(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        int taille = 5;

        List<Stage> tousLesStages = stageService.findAll();

        // Recherche par sujet, étudiant ou entreprise
        List<Stage> stagesFiltres = tousLesStages.stream()
                .filter(stage -> {
                    if (motCle == null || motCle.isBlank()) {
                        return true;
                    }

                    String recherche = motCle.toLowerCase(Locale.ROOT);

                    String sujet = stage.getSujet() == null
                            ? ""
                            : stage.getSujet().toLowerCase(Locale.ROOT);

                    String nomEtudiant = "";
                    if (stage.getEtudiant() != null) {
                        nomEtudiant = (
                                stage.getEtudiant().getNom() + " "
                                + stage.getEtudiant().getPrenom()
                        ).toLowerCase(Locale.ROOT);
                    }

                    String nomEntreprise = "";
                    if (stage.getEntreprise() != null
                            && stage.getEntreprise().getNom() != null) {
                        nomEntreprise = stage.getEntreprise()
                                .getNom().toLowerCase(Locale.ROOT);
                    }

                    return sujet.contains(recherche)
                            || nomEtudiant.contains(recherche)
                            || nomEntreprise.contains(recherche);
                })
                .toList();

        int total = stagesFiltres.size();
        int totalPages = (int) Math.ceil((double) total / taille);

        // Éviter les pages invalides
        if (page < 0) {
            page = 0;
        }

        if (totalPages > 0 && page >= totalPages) {
            page = totalPages - 1;
        }

        int debut = Math.min(page * taille, total);
        int fin = Math.min(debut + taille, total);

        List<Stage> contenu = stagesFiltres.subList(debut, fin);

        Page<Stage> pageStages = new PageImpl<>(
                contenu,
                PageRequest.of(page, taille),
                total
        );

        model.addAttribute("stages", pageStages);
        model.addAttribute("motCle", motCle);
        model.addAttribute("pageActuelle", page);

        return "stages/liste";
    }

    // Détail d'un stage
    @GetMapping("/{id}")
    public String detail(
            @PathVariable Long id,
            Model model) {

        Stage stage = stageService.findById(id);

        model.addAttribute("stage", stage);
        model.addAttribute(
                "observations",
                stageService.getObservations(id)
        );

        return "stages/detail";
    }

    // Déclaration de l'avancement
    @PostMapping("/{id}/avancement")
    public String declarerAvancement(
            @PathVariable Long id,
            @RequestParam int pourcentage,
            RedirectAttributes redirectAttributes) {

        try {
            stageService.declarerAvancement(id, pourcentage);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Avancement du stage mis à jour avec succès."
            );

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/stages/" + id;
    }

    // Validation du stage
    @PostMapping("/{id}/valider")
    public String valider(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            stageService.validerEtape(id);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Stage validé avec succès."
            );

        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/stages/" + id;
    }
}
