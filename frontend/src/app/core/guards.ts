import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { Auth } from './auth';

export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(Auth);
  return auth.isLoggedIn()
    ? true
    : inject(Router).createUrlTree(['/ingresar'], { queryParams: { volver: state.url } });
};

export const guestGuard: CanActivateFn = () => {
  const auth = inject(Auth);
  return auth.isLoggedIn() ? inject(Router).createUrlTree(['/ruta']) : true;
};
