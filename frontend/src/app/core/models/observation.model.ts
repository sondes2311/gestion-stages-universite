export interface Observation {
  id: number;
  contenu: string;
  date: string;
  stageId: number;
}

export interface ObservationRequest {
  contenu: string;
}
