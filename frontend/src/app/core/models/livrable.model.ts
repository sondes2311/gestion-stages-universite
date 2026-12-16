export interface Livrable {
  id: number;
  nom: string;
  lienUrl: string;
  dateDepot: string;
  stageId: number;
}

export interface LivrableRequest {
  nom: string;
  lienUrl: string;
}
