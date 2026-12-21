import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../../../core/services/auth.service';

/** Allows only users with the SHELTER role. Redirects others to /adoption. */
export const shelterGuard: CanActivateFn = () => {
  const auth   = inject(AuthService);
  const router = inject(Router);
  return auth.currentUser()?.role === 'SHELTER'
    ? true
    : router.createUrlTree(['/adoption']);
};
