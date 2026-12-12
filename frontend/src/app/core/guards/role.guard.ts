import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from '../services/auth.service';

import { Role } from '../models/role.model';

export const roleGuard: CanActivateFn = (route) => {

  const authService = inject(AuthService);

  const router = inject(Router);

  if (!authService.isAuthenticated()) {
    return router.createUrlTree(['/login']);
  }

  const roles = route.data['roles'] as Role[] | undefined;

  if (roles?.length && authService.hasAnyRole(roles)) {
    return true;
  }

  // Redirection vers l'espace correspondant au rôle
  switch (authService.role()) {

    case 'ADMIN':
      return router.createUrlTree(['/admin/dashboard']);

    case 'ENSEIGNANT':
      return router.createUrlTree(['/enseignant/dashboard']);

    case 'ETUDIANT':
      return router.createUrlTree(['/etudiant/dashboard']);

    default:
      return router.createUrlTree(['/login']);
  }
};
