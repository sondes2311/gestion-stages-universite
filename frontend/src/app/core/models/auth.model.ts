import { Role } from './role.model';

export interface UtilisateurConnecte {
  id: number;
  nom: string;
  prenom: string;
  email: string;
  role: Role;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface JwtResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  utilisateur: UtilisateurConnecte;
}
