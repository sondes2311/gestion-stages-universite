
package com.universite.stages.presentation.mvc;

import com.universite.stages.business.service.EnseignantService;
import com.universite.stages.business.service.EtudiantService;
import com.universite.stages.data.entity.Etudiant;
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
@RequestMapping("/affectations")
public class AffectationController {

    private static final int TAILLE_PAGE = 5;

    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;

    public AffectationController(
            EtudiantService etudiantService,
            EnseignantService enseignantService) {
        this.etudiantService = etudiantService;
        this.enseignantService = enseignantService;
    }

    // Afficher les étudiants avec recherche et pagination
    @GetMapping
    public String liste(
            @RequestParam(required = false, defaultValue = "") String motCle,
            @RequestParam(defaultValue = "0") int page,
            Model model) {

        // Récupérer tous les étudiants
        List<Etudiant> tousLesEtudiants = etudiantService.findAll();

        // Recherche par étudiant ou par encadrant
        String recherche = motCle.trim().toLowerCase(Locale.ROOT);

        List<Etudiant> etudiantsFiltres = tousLesEtudiants.stream()
                .filter(etudiant -> {
                    if (recherche.isEmpty()) {
                        return true;
                    }

                    String nom = etudiant.getNom() == null
                            ? "" : etudiant.getNom().toLowerCase(Locale.ROOT);

                    String prenom = etudiant.getPrenom() == null
                            ? "" : etudiant.getPrenom().toLowerCase(Locale.ROOT);

                    String email = etudiant.getEmail() == null
                            ? "" : etudiant.getEmail().toLowerCase(Locale.ROOT);

                    String filiere = etudiant.getFiliere() == null
                            ? "" : etudiant.getFiliere().toLowerCase(Locale.ROOT);

                    String nomEncadrant = "";
                    String prenomEncadrant = "";

                    if (etudiant.getEncadrant() != null) {
                        nomEncadrant = etudiant.getEncadrant().getNom() == null
                                ? "" : etudiant.getEncadrant().getNom().toLowerCase(Locale.ROOT);

                        prenomEncadrant = etudiant.getEncadrant().getPrenom() == null
                                ? "" : etudiant.getEncadrant().getPrenom().toLowerCase(Locale.ROOT);
                    }

                    return nom.contains(recherche)
                            || prenom.contains(recherche)
                            || email.contains(recherche)
                            || filiere.contains(recherche)
                            || nomEncadrant.contains(recherche)
                            || prenomEncadrant.contains(recherche);
                })
                .toList();

        // Calculer le nombre de pages
        int totalElements = etudiantsFiltres.size();
        int totalPages = (int) Math.ceil((double) totalElements / TAILLE_PAGE);

        // Vérifier que le numéro de page est valide
        if (page < 0) {
            page = 0;
        }

        if (totalPages > 0 && page >= totalPages) {
            page = totalPages - 1;
        }

        // Extraire les étudiants de la page actuelle
        int debut = page * TAILLE_PAGE;
        int fin = Math.min(debut + TAILLE_PAGE, totalElements);

        List<Etudiant> contenuPage = etudiantsFiltres.subList(debut, fin);

        Page<Etudiant> pageEtudiants = new PageImpl<>(
                contenuPage,
                PageRequest.of(page, TAILLE_PAGE),
                totalElements
        );

        // Envoyer les données à Thymeleaf
        model.addAttribute("etudiants", pageEtudiants);
        model.addAttribute("enseignants", enseignantService.findAll());
        model.addAttribute("motCle", motCle);
        model.addAttribute("currentPage", page);

        return "affectations/liste";
    }

    // Affecter un enseignant à un étudiant
    @PostMapping("/enregistrer")
    public String enregistrer(
            @RequestParam Long etudiantId,
            @RequestParam Long enseignantId,
            @RequestParam(required = false, defaultValue = "") String motCle,
            @RequestParam(required = false, defaultValue = "0") int page,
            RedirectAttributes redirectAttributes) {

        try {
            etudiantService.affecterEnseignant(etudiantId, enseignantId);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "L'enseignant a été affecté à l'étudiant avec succès."
            );

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "Erreur lors de l'affectation : " + e.getMessage()
            );
        }

        // Conserver la recherche et la page après l'affectation
        redirectAttributes.addAttribute("motCle", motCle);
        redirectAttributes.addAttribute("page", page);

        return "redirect:/affectations";
    }
}
