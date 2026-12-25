import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Livrable,
  LivrableRequest
} from '../models/livrable.model';

@Injectable({
  providedIn: 'root'
})
export class LivrableService {

  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api';

  findByStageId(
    stageId: number
  ): Observable<Livrable[]> {
    return this.http.get<Livrable[]>(
      `${this.apiUrl}/stages/${stageId}/livrables`
    );
  }

  findById(id: number): Observable<Livrable> {
    return this.http.get<Livrable>(
      `${this.apiUrl}/livrables/${id}`
    );
  }

  create(
    stageId: number,
    data: LivrableRequest
  ): Observable<Livrable> {
    return this.http.post<Livrable>(
      `${this.apiUrl}/stages/${stageId}/livrables`,
      data
    );
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/livrables/${id}`
    );
  }
}
