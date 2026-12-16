export interface Dashboard {

  totalEtudiants: number;
  totalEnseignants: number;
  totalEntreprises: number;
  totalStages: number;

  etudiantsAvecStage: number;
  etudiantsSansStage: number;

  etudiantsAvecEncadrant: number;
  etudiantsSansEncadrant: number;

  stagesEnCours: number;
  stagesTermines: number;
  stagesValides: number;
  stagesAbandonnes: number;

  avancementMoyen: number;

  tauxAffectationStages: number;
  tauxAffectationEncadrants: number;

  stagesParStatut: Record<string, number>;
  stagesParEntreprise: Record<string, number>;
}
