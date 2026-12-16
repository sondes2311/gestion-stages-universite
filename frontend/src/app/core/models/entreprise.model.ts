export interface Entreprise {

  id: number;

  nom: string;

  adresse: string;

  secteur: string;

  image?: string | null;
}

export interface EntrepriseRequest {

  nom: string;

  adresse: string;

  secteur: string;

  image?: string | null;
}
