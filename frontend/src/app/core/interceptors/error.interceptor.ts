import { inject } from '@angular/core';

import {
  HttpInterceptorFn,
  HttpErrorResponse
} from '@angular/common/http';

import { Router } from '@angular/router';

import { catchError, throwError } from 'rxjs';

import { AuthService } from '../services/auth.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {

  const authService = inject(AuthService);

  const router = inject(Router);

  return next(req).pipe(

    catchError((error: HttpErrorResponse) => {

      // Traiter uniquement les erreurs de notre API REST
      if (
        req.url.startsWith('/api/') &&
        error.status === 401 &&
        req.url !== '/api/auth/login'
      ) {

        const token = authService.getToken();

        // Verifier que le JWT rejete est toujours le JWT courant
        if (
          token &&
          req.headers.get('Authorization') === `Bearer ${token}`
        ) {

          authService.logout();

          router.navigate(['/login']);
        }
      }

      // Transmettre l'erreur au composant
      return throwError(() => error);
    })
  );
};
