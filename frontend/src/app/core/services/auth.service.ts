import {
  Injectable,
  inject,
  signal,
  computed
} from '@angular/core';

import { HttpClient } from '@angular/common/http';

import { Observable, tap } from 'rxjs';

import {
  LoginRequest,
  JwtResponse,
  UtilisateurConnecte
} from '../models/auth.model';

import { Role } from '../models/role.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = '/api/auth';

  // Recuperer le JWT apres actualisation
  private readonly accessToken = signal<string | null>(
    sessionStorage.getItem('accessToken')
  );

  // Recuperer les informations de l'utilisateur
  private readonly currentUser =
    signal<UtilisateurConnecte | null>(
      this.loadStoredUser()
    );

  readonly utilisateur = this.currentUser.asReadonly();

  readonly isAuthenticated = computed(() =>
    this.accessToken() !== null &&
    this.currentUser() !== null
  );

  readonly role = computed(() =>
    this.currentUser()?.role ?? null
  );


  // Charger l'utilisateur depuis sessionStorage
  private loadStoredUser(): UtilisateurConnecte | null {

    const user = sessionStorage.getItem('utilisateur');

    if (!user) {
      return null;
    }

    try {

      return JSON.parse(user) as UtilisateurConnecte;

    } catch {

      sessionStorage.removeItem('utilisateur');
      sessionStorage.removeItem('accessToken');

      return null;
    }
  }


  // Connexion
  login(data: LoginRequest): Observable<JwtResponse> {

    return this.http
      .post<JwtResponse>(`${this.apiUrl}/login`, data)
      .pipe(

        tap(response => {

          sessionStorage.setItem(
            'accessToken',
            response.accessToken
          );

          sessionStorage.setItem(
            'utilisateur',
            JSON.stringify(response.utilisateur)
          );

          this.accessToken.set(response.accessToken);

          this.currentUser.set(response.utilisateur);
        })
      );
  }


  // Recuperer le JWT
  getToken(): string | null {

    return this.accessToken();
  }


  // Recuperer l'utilisateur connecte
  getCurrentUser(): Observable<UtilisateurConnecte> {

    return this.http
      .get<UtilisateurConnecte>(`${this.apiUrl}/me`)
      .pipe(

        tap(utilisateur => {

          this.currentUser.set(utilisateur);

          sessionStorage.setItem(
            'utilisateur',
            JSON.stringify(utilisateur)
          );
        })
      );
  }


  // Verifier un role
  hasRole(role: Role): boolean {

    return this.role() === role;
  }


  // Verifier plusieurs roles
  hasAnyRole(roles: Role[]): boolean {

    const currentRole = this.role();

    return currentRole !== null &&
           roles.includes(currentRole);
  }


  // Deconnexion
  logout(): void {

    sessionStorage.removeItem('accessToken');

    sessionStorage.removeItem('utilisateur');

    this.accessToken.set(null);

    this.currentUser.set(null);
  }
}
