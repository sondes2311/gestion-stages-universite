import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Stage,
  StageRequest,
  AvancementRequest
} from '../models/stage.model';

@Injectable({
  providedIn: 'root'
})
export class StageService {

  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/stages';

  findAll(): Observable<Stage[]> {
    return this.http.get<Stage[]>(this.apiUrl);
  }

  findById(id: number): Observable<Stage> {
    return this.http.get<Stage>(
      `${this.apiUrl}/${id}`
    );
  }

  create(data: StageRequest): Observable<Stage> {
    return this.http.post<Stage>(
      this.apiUrl, data
    );
  }

  update(
    id: number,
    data: StageRequest
  ): Observable<Stage> {
    return this.http.put<Stage>(
      `${this.apiUrl}/${id}`, data
    );
  }

  declarerAvancement(
    id: number,
    data: AvancementRequest
  ): Observable<Stage> {
    return this.http.put<Stage>(
      `${this.apiUrl}/${id}/avancement`, data
    );
  }

validateInternship(id: number): Observable<Stage> {

  return this.http.put<Stage>(
    `${this.apiUrl}/${id}/validation`,
    null
  );
}
}
