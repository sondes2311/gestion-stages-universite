import { Role } from './role.model';

export interface Etudiant {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  role: Role;
  actif: boolean;
  numeroEtudiant: string;
  filiere: string;

  encadrantId: number | null;
  encadrantNom: string | null;
  encadrantPrenom: string | null;

  stageId: number | null;
}

export interface EtudiantRequest {
  nom: string;
  prenom: string;
  email: string;
  numeroEtudiant: string;
  filiere: string;
  motDePasse?: string;
}

export interface AffectationRequest {
  enseignantId: number;
}
