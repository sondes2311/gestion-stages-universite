export interface Reunion {
  id: number;
  titre: string;
  dateHeure: string;
  stageId: number;
}

export interface ReunionRequest {
  titre: string;
  dateHeure: string;
}
