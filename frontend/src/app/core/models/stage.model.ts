import { StatutStage } from './statut-stage.model';

export interface Stage {
  id: number;
  sujet: string;
  dateDebut: string;
  dateFin: string;
  statut: StatutStage;
  pourcentageAvancement: number;

  etudiantId: number;
  etudiantNom: string;
  etudiantPrenom: string;

  entrepriseId: number | null;
  entrepriseNom: string | null;

  encadrantId: number | null;
  encadrantNom: string | null;
  encadrantPrenom: string | null;
}

export interface StageRequest {
  sujet: string;
  dateDebut: string;
  dateFin: string;
  etudiantId: number;
  entrepriseId: number;
}

export interface AvancementRequest {
  pourcentage: number;
}
