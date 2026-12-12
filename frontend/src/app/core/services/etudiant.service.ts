import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Etudiant,
  EtudiantRequest,
  AffectationRequest
} from '../models/etudiant.model';

@Injectable({
  providedIn: 'root'
})
export class EtudiantService {

  private readonly http = inject(HttpClient);
  private readonly apiUrl = '/api/etudiants';

  findAll(): Observable<Etudiant[]> {
    return this.http.get<Etudiant[]>(this.apiUrl);
  }

  findById(id: number): Observable<Etudiant> {
    return this.http.get<Etudiant>(
      `${this.apiUrl}/${id}`
    );
  }

  create(data: EtudiantRequest): Observable<Etudiant> {
    return this.http.post<Etudiant>(
      this.apiUrl, data
    );
  }

  update(
    id: number,
    data: EtudiantRequest
  ): Observable<Etudiant> {
    return this.http.put<Etudiant>(
      `${this.apiUrl}/${id}`, data
    );
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/${id}`
    );
  }

  deactivate(id: number): Observable<Etudiant> {
    return this.http.patch<Etudiant>(
      `${this.apiUrl}/${id}/deactivate`, {}
    );
  }

  activate(id: number): Observable<Etudiant> {
    return this.http.patch<Etudiant>(
      `${this.apiUrl}/${id}/activate`, {}
    );
  }

  affecterEnseignant(
    id: number,
    data: AffectationRequest
  ): Observable<Etudiant> {
    return this.http.put<Etudiant>(
      `${this.apiUrl}/${id}/enseignant`, data
    );
  }
}
