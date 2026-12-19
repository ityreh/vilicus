import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { AuthService } from '@modules/identity/services/auth.service';

/**
 * Requires a session. On the first navigation it asks /auth/me; if that fails
 * it decides between /setup (nothing configured yet) and /login.
 */
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.member()) {
    return true;
  }
  return auth.me().pipe(
    map(() => true),
    catchError(() =>
      auth.setupStatus().pipe(
        map(status => router.createUrlTree(status.needsSetup ? ['/setup'] : ['/login'])),
        catchError(() => of(router.createUrlTree(['/login'])))
      )
    )
  );
};

/** Must run below authGuard, which populates the member. */
export const adminGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth.isAdmin() ? true : router.createUrlTree(['/dashboard']);
};
