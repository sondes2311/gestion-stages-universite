import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Enseignant,
  EnseignantRequest
} from '../models/enseignant.model';

import { Etudiant } from '../models/etudiant.model';

@Injectable({
  providedIn: 'root'
})
export class EnseignantService {

  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/enseignants';

  findAll(): Observable<Enseignant[]> {
    return this.http.get<Enseignant[]>(this.apiUrl);
  }

  findById(id: number): Observable<Enseignant> {
    return this.http.get<Enseignant>(
      `${this.apiUrl}/${id}`
    );
  }

  create(
    data: EnseignantRequest
  ): Observable<Enseignant> {
    return this.http.post<Enseignant>(
      this.apiUrl, data
    );
  }

  update(
    id: number,
    data: EnseignantRequest
  ): Observable<Enseignant> {
    return this.http.put<Enseignant>(
      `${this.apiUrl}/${id}`, data
    );
  }

  getEtudiants(
    id: number
  ): Observable<Etudiant[]> {
    return this.http.get<Etudiant[]>(
      `${this.apiUrl}/${id}/etudiants`
    );
  }

  deactivate(id: number): Observable<Enseignant> {
    return this.http.patch<Enseignant>(
      `${this.apiUrl}/${id}/deactivate`, {}
    );
  }

  activate(id: number): Observable<Enseignant> {
    return this.http.patch<Enseignant>(
      `${this.apiUrl}/${id}/activate`, {}
    );
  }
}
