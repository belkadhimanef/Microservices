import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../../core/services/auth.service';

/**
 * Protects routes that only SHELTER users may access.
 * Redirects to /pets if the user has a different role.
 */
export const shelterGuard: CanActivateFn = () => {
  const auth   = inject(AuthService);
  const router = inject(Router);

  if (auth.currentUser()?.role === 'SHELTER') {
    return true;
  }

  return router.createUrlTree(['/pets']);
};
