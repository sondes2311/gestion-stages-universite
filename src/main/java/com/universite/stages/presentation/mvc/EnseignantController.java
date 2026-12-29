
package com.universite.stages.presentation.mvc;

import com.universite.stages.business.service.EnseignantService;
import com.universite.stages.data.entity.Enseignant;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/enseignants")
public class EnseignantController {

    private final EnseignantService enseignantService;

    public EnseignantController(EnseignantService enseignantService) {
        this.enseignantService = enseignantService;
    }

    // Liste, recherche et pagination
    @GetMapping
    public String liste(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        List<Enseignant> enseignants = enseignantService.findAll();

        String recherche = motCle.trim().toLowerCase(Locale.ROOT);

        List<Enseignant> resultats = enseignants.stream()
                .filter(e -> recherche.isEmpty()
                        || contient(e.getNom(), recherche)
                        || contient(e.getPrenom(), recherche)
                        || contient(e.getEmail(), recherche)
                        || contient(e.getDepartement(), recherche))
                .toList();

        int taillePage = 5;
        int total = resultats.size();
        int totalPages = (int) Math.ceil((double) total / taillePage);

        if (page < 0) {
            page = 0;
        }

        if (totalPages > 0 && page >= totalPages) {
            page = totalPages - 1;
        }

        int debut = Math.min(page * taillePage, total);
        int fin = Math.min(debut + taillePage, total);

        List<Enseignant> contenu = resultats.subList(debut, fin);

        Page<Enseignant> pageEnseignants = new PageImpl<>(
                contenu,
                PageRequest.of(page, taillePage),
                total
        );

        model.addAttribute("pageEnseignants", pageEnseignants);
        model.addAttribute("motCle", motCle);
        model.addAttribute("pageCourante", page);
        model.addAttribute("pages", totalPages);

        return "enseignants/liste";
    }

    // Formulaire d'ajout
    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("enseignant", new Enseignant());
        model.addAttribute("mode", "ajout");

        return "enseignants/formulaire";
    }

    // Formulaire de modification
    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {

        Enseignant enseignant = enseignantService.findById(id);

        if (enseignant == null) {
            return "redirect:/enseignants";
        }

        model.addAttribute("enseignant", enseignant);
        model.addAttribute("mode", "modification");

        return "enseignants/formulaire";
    }

    // Enregistrer un nouvel enseignant ou modifier un enseignant existant
    @PostMapping("/enregistrer")
    public String enregistrer(
            @Valid @ModelAttribute("enseignant") Enseignant enseignant,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "mode",
                    enseignant.getId() == null ? "ajout" : "modification"
            );

            return "enseignants/formulaire";
        }

        if (enseignant.getId() == null) {

            enseignantService.save(enseignant);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Enseignant ajouté avec succès."
            );

        } else {

            Enseignant existant =
                    enseignantService.findById(enseignant.getId());

            if (existant == null) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "Enseignant introuvable."
                );

                return "redirect:/enseignants";
            }

            existant.setNom(enseignant.getNom());
            existant.setPrenom(enseignant.getPrenom());
            existant.setEmail(enseignant.getEmail());
            existant.setDepartement(enseignant.getDepartement());

            enseignantService.save(existant);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Enseignant modifié avec succès."
            );
        }

        return "redirect:/enseignants";
    }

    // Supprimer un enseignant
    @PostMapping("/{id}/supprimer")
public String supprimer(
        @PathVariable Long id,
        RedirectAttributes redirectAttributes) {

    redirectAttributes.addFlashAttribute(
            "error",
            "La suppression d'un enseignant n'est pas disponible."
    );

    return "redirect:/enseignants";
}
    // Consulter les étudiants affectés à un enseignant
    @GetMapping("/{id}/etudiants")
    public String etudiantsAffectes(
            @PathVariable Long id,
            Model model) {

        Enseignant enseignant = enseignantService.findById(id);

        if (enseignant == null) {
            return "redirect:/enseignants";
        }

        model.addAttribute("enseignant", enseignant);
        model.addAttribute(
                "etudiants",
                enseignantService.getEtudiantsAffectes(id)
        );

        return "espace-enseignant/etudiants";
    }

    private boolean contient(String valeur, String recherche) {
        return valeur != null
                && valeur.toLowerCase(Locale.ROOT).contains(recherche);
    }
}
