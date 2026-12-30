package com.universite.stages.business.impl;

import com.universite.stages.business.service.DashboardService;
import com.universite.stages.business.service.EtudiantService;
import com.universite.stages.business.service.EnseignantService;
import com.universite.stages.business.service.EntrepriseService;
import com.universite.stages.business.service.StageService;

import com.universite.stages.data.entity.Etudiant;
import com.universite.stages.data.entity.Stage;
import com.universite.stages.data.entity.StatutStage;

import com.universite.stages.presentation.dto.DashboardDTO;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final EtudiantService etudiantService;
    private final EnseignantService enseignantService;
    private final EntrepriseService entrepriseService;
    private final StageService stageService;

    @Override
    public DashboardDTO getStatistiques() {

        // 1. Recuperation des donnees

        List<Etudiant> etudiants = etudiantService.findAll();

        List<Stage> stages = stageService.findAll();

        long totalEtudiants = etudiants.size();

        long totalEnseignants =
                enseignantService.findAll().size();

        long totalEntreprises =
                entrepriseService.findAll().size();

        long totalStages = stages.size();


        // 2. Affectation des stages

        long etudiantsAvecStage = etudiants.stream()
                .filter(e -> e.getStage() != null)
                .count();

        long etudiantsSansStage =
                totalEtudiants - etudiantsAvecStage;


        // 3. Affectation des encadrants

        long etudiantsAvecEncadrant = etudiants.stream()
                .filter(e -> e.getEncadrant() != null)
                .count();

        long etudiantsSansEncadrant =
                totalEtudiants - etudiantsAvecEncadrant;


        // 4. Repartition des stages par statut

        Map<String, Long> stagesParStatut =
                new LinkedHashMap<>();

        for (StatutStage statut : StatutStage.values()) {

            long nombre = stages.stream()
                    .filter(s -> s.getStatut() == statut)
                    .count();

            stagesParStatut.put(statut.name(), nombre);
        }

        // Prendre en compte les stages sans statut
        long stagesSansStatut = stages.stream()
                .filter(s -> s.getStatut() == null)
                .count();

        if (stagesSansStatut > 0) {
            stagesParStatut.put(
                    "NON_DEFINI", stagesSansStatut
            );
        }

        long stagesEnCours =
                stagesParStatut.getOrDefault("EN_COURS", 0L);

        long stagesTermines =
                stagesParStatut.getOrDefault("TERMINE", 0L);

        long stagesValides =
                stagesParStatut.getOrDefault("VALIDE", 0L);

        long stagesAbandonnes =
                stagesParStatut.getOrDefault("ABANDONNE", 0L);


        // 5. Calcul de l'avancement moyen

        double avancementMoyen = stages.stream()
                .mapToInt(Stage::getPourcentageAvancement)
                .average()
                .orElse(0.0);


        // 6. Calcul des taux d'affectation

        double tauxAffectationStages = calculerTaux(
                etudiantsAvecStage,
                totalEtudiants
        );

        double tauxAffectationEncadrants = calculerTaux(
                etudiantsAvecEncadrant,
                totalEtudiants
        );


        // 7. Repartition des stages par entreprise

        Map<String, Long> stagesParEntreprise = stages.stream()
                .collect(Collectors.groupingBy(
                        stage -> {

                            if (stage.getEntreprise() == null) {
                                return "Sans entreprise";
                            }

                            return stage.getEntreprise().getNom()
                                    + " (#"
                                    + stage.getEntreprise().getId()
                                    + ")";
                        },
                        LinkedHashMap::new,
                        Collectors.counting()
                ));


        // 8. Construction du DTO de reponse

        return DashboardDTO.builder()

                .totalEtudiants(totalEtudiants)
                .totalEnseignants(totalEnseignants)
                .totalEntreprises(totalEntreprises)
                .totalStages(totalStages)

                .etudiantsAvecStage(etudiantsAvecStage)
                .etudiantsSansStage(etudiantsSansStage)

                .etudiantsAvecEncadrant(etudiantsAvecEncadrant)
                .etudiantsSansEncadrant(etudiantsSansEncadrant)

                .stagesEnCours(stagesEnCours)
                .stagesTermines(stagesTermines)
                .stagesValides(stagesValides)
                .stagesAbandonnes(stagesAbandonnes)

                .avancementMoyen(arrondir(avancementMoyen))

                .tauxAffectationStages(tauxAffectationStages)

                .tauxAffectationEncadrants(
                        tauxAffectationEncadrants
                )

                .stagesParStatut(stagesParStatut)
                .stagesParEntreprise(stagesParEntreprise)

                .build();
    }


    // Calculer un pourcentage sans division par zero
    private double calculerTaux(long nombre, long total) {

        if (total == 0) {
            return 0.0;
        }

        return arrondir(
                (nombre * 100.0) / total
        );
    }


    // Arrondir a deux chiffres apres la virgule
    private double arrondir(double valeur) {

        return Math.round(valeur * 100.0) / 100.0;
    }
}