import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Observation,
  ObservationRequest
} from '../models/observation.model';

@Injectable({
  providedIn: 'root'
})
export class ObservationService {

  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/stages';

  findByStageId(
    stageId: number
  ): Observable<Observation[]> {
    return this.http.get<Observation[]>(
      `${this.apiUrl}/${stageId}/observations`
    );
  }

  create(
    stageId: number,
    data: ObservationRequest
  ): Observable<Observation> {
    return this.http.post<Observation>(
      `${this.apiUrl}/${stageId}/observations`,
      data
    );
  }
}
