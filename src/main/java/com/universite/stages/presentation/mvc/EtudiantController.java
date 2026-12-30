
package com.universite.stages.presentation.mvc;

import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.universite.stages.business.service.EtudiantService;
import com.universite.stages.data.entity.Etudiant;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/etudiants")
public class EtudiantController {

    private final EtudiantService etudiantService;

    public EtudiantController(EtudiantService etudiantService) {
        this.etudiantService = etudiantService;
    }

    // Afficher la liste, rechercher et paginer
    @GetMapping
    public String liste(
            @RequestParam(defaultValue = "") String motCle,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        List<Etudiant> etudiants = etudiantService.findAll();

        String recherche = motCle.trim().toLowerCase(Locale.ROOT);

        List<Etudiant> resultats = etudiants.stream()
                .filter(e -> recherche.isEmpty()
                        || contient(e.getNom(), recherche)
                        || contient(e.getPrenom(), recherche)
                        || contient(e.getEmail(), recherche)
                        || contient(e.getNumeroEtudiant(), recherche)
                        || contient(e.getFiliere(), recherche))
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

        List<Etudiant> contenu = resultats.subList(debut, fin);

        Page<Etudiant> pageEtudiants = new PageImpl<>(
                contenu,
                PageRequest.of(page, taillePage),
                total
        );

        model.addAttribute("pageEtudiants", pageEtudiants);
        model.addAttribute("motCle", motCle);
        model.addAttribute("pageCourante", page);
        model.addAttribute("pages", totalPages);

        return "etudiants/liste";
    }

    // Afficher le formulaire d'ajout
    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("etudiant", new Etudiant());
        model.addAttribute("mode", "ajout");

        return "etudiants/formulaire";
    }

    // Afficher le formulaire de modification
    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {

        Etudiant etudiant = etudiantService.findById(id);

        if (etudiant == null) {
            return "redirect:/etudiants";
        }

        model.addAttribute("etudiant", etudiant);
        model.addAttribute("mode", "modification");

        return "etudiants/formulaire";
    }

    // Ajouter ou modifier un étudiant
    @PostMapping("/enregistrer")
    public String enregistrer(
            @Valid @ModelAttribute("etudiant") Etudiant etudiant,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute(
                    "mode",
                    etudiant.getId() == null ? "ajout" : "modification"
            );

            return "etudiants/formulaire";
        }

        if (etudiant.getId() == null) {

            // La logique métier gère le rôle et le mot de passe.
            etudiantService.save(etudiant);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Étudiant ajouté avec succès."
            );

        } else {

            Etudiant existant = etudiantService.findById(etudiant.getId());

            if (existant == null) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "Étudiant introuvable."
                );

                return "redirect:/etudiants";
            }

            // Modifier uniquement les informations du formulaire.
            // On préserve le mot de passe, le rôle, l'encadrant,
            // le statut actif et le stage existant.
            existant.setNom(etudiant.getNom());
            existant.setPrenom(etudiant.getPrenom());
            existant.setEmail(etudiant.getEmail());
            existant.setNumeroEtudiant(etudiant.getNumeroEtudiant());
            existant.setFiliere(etudiant.getFiliere());

            etudiantService.save(existant);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Étudiant modifié avec succès."
            );
        }

        return "redirect:/etudiants";
    }

    // Supprimer un étudiant
    @PostMapping("/{id}/supprimer")
    public String supprimer(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        etudiantService.delete(id);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Étudiant supprimé avec succès."
        );

        return "redirect:/etudiants";
    }

    // Vérifier si une valeur contient le texte recherché
    private boolean contient(String valeur, String recherche) {
        return valeur != null
                && valeur.toLowerCase(Locale.ROOT).contains(recherche);
    }
}
