import { Role } from './role.model';

export interface Enseignant {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  role: Role;
  actif: boolean;
  departement: string;
}

export interface EnseignantRequest {
  nom: string;
  prenom: string;
  email: string;
  departement: string;
  motDePasse?: string;
}
