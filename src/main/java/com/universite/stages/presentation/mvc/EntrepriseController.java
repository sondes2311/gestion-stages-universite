
package com.universite.stages.presentation.mvc;

import com.universite.stages.business.service.EntrepriseService;
import com.universite.stages.data.entity.Entreprise;
import com.universite.stages.exception.BusinessException;
import com.universite.stages.exception.ResourceNotFoundException;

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
@RequestMapping("/entreprises")
public class EntrepriseController {

    private final EntrepriseService entrepriseService;

    private static final int TAILLE_PAGE = 5;

    public EntrepriseController(EntrepriseService entrepriseService) {
        this.entrepriseService = entrepriseService;
    }

    // Afficher la liste avec recherche et pagination
    @GetMapping
    public String liste(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        // Récupérer toutes les entreprises
        List<Entreprise> toutesLesEntreprises =
                entrepriseService.findAll();

        // Recherche par nom, adresse ou secteur
        String recherche = motCle.trim().toLowerCase(Locale.ROOT);

        List<Entreprise> resultats = toutesLesEntreprises.stream()
                .filter(entreprise ->
                        recherche.isEmpty()
                        || (entreprise.getNom() != null
                            && entreprise.getNom().toLowerCase(Locale.ROOT)
                            .contains(recherche))
                        || (entreprise.getAdresse() != null
                            && entreprise.getAdresse().toLowerCase(Locale.ROOT)
                            .contains(recherche))
                        || (entreprise.getSecteur() != null
                            && entreprise.getSecteur().toLowerCase(Locale.ROOT)
                            .contains(recherche))
                )
                .toList();

        // Éviter les numéros de page négatifs
        int pageIndex = Math.max(page, 0);

        // Calcul du nombre total de pages
        int totalPages = (int) Math.ceil(
                (double) resultats.size() / TAILLE_PAGE
        );

        // Si la page demandée dépasse la dernière page
        if (totalPages > 0 && pageIndex >= totalPages) {
            pageIndex = totalPages - 1;
        }

        // Pagination
        PageRequest pageable = PageRequest.of(pageIndex, TAILLE_PAGE);

        int debut = (int) pageable.getOffset();
        int fin = Math.min(debut + TAILLE_PAGE, resultats.size());

        List<Entreprise> contenuPage =
                resultats.subList(debut, fin);

        Page<Entreprise> pageEntreprises = new PageImpl<>(
                contenuPage,
                pageable,
                resultats.size()
        );

        model.addAttribute("entreprises", pageEntreprises);
        model.addAttribute("motCle", motCle);
        model.addAttribute("currentPage", pageIndex);

        return "entreprises/liste";
    }

    // Afficher le formulaire d'ajout
    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("entreprise", new Entreprise());
        model.addAttribute("mode", "ajout");

        return "entreprises/formulaire";
    }

    // Afficher le formulaire de modification
    @GetMapping("/{id}/modifier")
    public String modifier(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            Entreprise entreprise = entrepriseService.findById(id);

            model.addAttribute("entreprise", entreprise);
            model.addAttribute("mode", "modification");

            return "entreprises/formulaire";

        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Entreprise introuvable."
            );

            return "redirect:/entreprises";
        }
    }

    // Ajouter ou modifier une entreprise
    @PostMapping("/enregistrer")
    public String enregistrer(
            @ModelAttribute("entreprise") Entreprise entreprise,
            RedirectAttributes redirectAttributes) {

        try {
            if (entreprise.getId() == null) {

                entrepriseService.save(entreprise);

                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Entreprise ajoutée avec succès."
                );

            } else {

                Entreprise entrepriseExistante =
                        entrepriseService.findById(entreprise.getId());

                entrepriseExistante.setNom(entreprise.getNom());
                entrepriseExistante.setAdresse(entreprise.getAdresse());
                entrepriseExistante.setSecteur(entreprise.getSecteur());

                entrepriseService.save(entrepriseExistante);

                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Entreprise modifiée avec succès."
                );
            }

        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Entreprise introuvable."
            );
        }

        return "redirect:/entreprises";
    }

    // Supprimer une entreprise
    @PostMapping("/{id}/supprimer")
    public String supprimer(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            entrepriseService.delete(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Entreprise supprimée avec succès."
            );

        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );

        } catch (ResourceNotFoundException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Entreprise introuvable."
            );
        }

        return "redirect:/entreprises";
    }
}
