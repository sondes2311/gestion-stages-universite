import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Entreprise,
  EntrepriseRequest
} from '../models/entreprise.model';

@Injectable({
  providedIn: 'root'
})
export class EntrepriseService {

  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/entreprises';

  findAll(): Observable<Entreprise[]> {
    return this.http.get<Entreprise[]>(this.apiUrl);
  }

  findById(id: number): Observable<Entreprise> {
    return this.http.get<Entreprise>(
      `${this.apiUrl}/${id}`
    );
  }

  create(
    data: EntrepriseRequest
  ): Observable<Entreprise> {
    return this.http.post<Entreprise>(
      this.apiUrl, data
    );
  }

  update(
    id: number,
    data: EntrepriseRequest
  ): Observable<Entreprise> {
    return this.http.put<Entreprise>(
      `${this.apiUrl}/${id}`, data
    );
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/${id}`
    );
  }
}
