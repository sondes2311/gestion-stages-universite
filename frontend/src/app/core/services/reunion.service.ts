import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Reunion,
  ReunionRequest
} from '../models/reunion.model';

@Injectable({
  providedIn: 'root'
})
export class ReunionService {

  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api';

  findByStageId(
    stageId: number
  ): Observable<Reunion[]> {
    return this.http.get<Reunion[]>(
      `${this.apiUrl}/stages/${stageId}/reunions`
    );
  }

  create(
    stageId: number,
    data: ReunionRequest
  ): Observable<Reunion> {
    return this.http.post<Reunion>(
      `${this.apiUrl}/stages/${stageId}/reunions`,
      data
    );
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/reunions/${id}`
    );
  }
}
