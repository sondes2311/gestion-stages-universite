export interface Livrable {
  id: number;
  nom: string;
  lienUrl: string;
  dateDepot: string;
  stageId: number;
  type: string;
}

export interface LivrableRequest {
  nom: string;
  lienUrl: string;
  type: string;
}
