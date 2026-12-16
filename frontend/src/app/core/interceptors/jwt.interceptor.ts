import { inject } from '@angular/core';

import { HttpInterceptorFn } from '@angular/common/http';

import { AuthService } from '../services/auth.service';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {

  const authService = inject(AuthService);

  const token = authService.getToken();

  // Ajouter le JWT uniquement aux API REST protegees
  if (
    token &&
    req.url.startsWith('/api/') &&
    req.url !== '/api/auth/login'
  ) {

    const authReq = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });

    return next(authReq);
  }

  return next(req);
};
