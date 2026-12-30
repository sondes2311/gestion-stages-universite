
package com.universite.stages.presentation.mvc;

import com.universite.stages.business.service.EnseignantService;
import com.universite.stages.business.service.EntrepriseService;
import com.universite.stages.business.service.EtudiantService;
import com.universite.stages.business.service.StageService;
import com.universite.stages.data.entity.Stage;
import com.universite.stages.data.entity.StatutStage;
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
import java.time.LocalDate;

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

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("stage", new Stage());
        model.addAttribute("etudiants", etudiantService.findAll());
        model.addAttribute("entreprises", entrepriseService.findAll());
        model.addAttribute("statuts", StatutStage.values());
        return "stages/formulaire";
    }

    @PostMapping("/enregistrer")
    public String enregistrer(
            @RequestParam String sujet,
            @RequestParam Long etudiantId,
            @RequestParam(required = false) Long entrepriseId,
            @RequestParam LocalDate dateDebut,
            @RequestParam LocalDate dateFin,
            @RequestParam(defaultValue = "EN_COURS") StatutStage statut,
            @RequestParam(defaultValue = "0") int pourcentageAvancement,
            RedirectAttributes redirectAttributes) {

        try {
            if (dateFin.isBefore(dateDebut)) {
                throw new IllegalArgumentException(
                        "La date de fin doit être postérieure à la date de début.");
            }

            if (pourcentageAvancement < 0 || pourcentageAvancement > 100) {
                throw new IllegalArgumentException(
                        "L'avancement doit être compris entre 0 et 100.");
            }

            var etudiant = etudiantService.findById(etudiantId);
            if (etudiant.getStage() != null) {
                throw new IllegalArgumentException(
                        "Cet étudiant possède déjà un stage.");
            }

            Stage stage = new Stage();
            stage.setSujet(sujet);
            stage.setEtudiant(etudiant);
            stage.setDateDebut(dateDebut);
            stage.setDateFin(dateFin);
            stage.setStatut(statut);
            stage.setPourcentageAvancement(pourcentageAvancement);

            if (entrepriseId != null) {
                stage.setEntreprise(entrepriseService.findById(entrepriseId));
            }

            etudiant.setStage(stage);
            stageService.save(stage);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Stage ajouté avec succès."
            );
            return "redirect:/stages";

        } catch (IllegalArgumentException | com.universite.stages.exception.ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/stages/nouveau";
        }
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
