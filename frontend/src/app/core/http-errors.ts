import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';

import { Auth } from './auth';
import { Problem } from './models';

/** Si el servidor responde 401 en una ruta protegida, la sesión venció: lleva al login. */
export const sessionInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(Auth);
  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401 && !req.url.startsWith('/api/auth/')) {
        auth.sessionExpired();
      }
      return throwError(() => error);
    }),
  );
};

/** Convierte cualquier error HTTP en un mensaje entendible en español. */
export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const problem = error.error as Problem | null;
    if (problem?.detail) {
      return problem.detail;
    }
    if (error.status === 0) {
      return 'No pudimos conectar con el servidor. Si es la primera visita del día, puede tardar hasta un minuto en despertar: intenta de nuevo.';
    }
    if (error.status === 403) {
      return 'Tu sesión de seguridad se renovó. Intenta de nuevo.';
    }
  }
  return 'Ocurrió un error inesperado. Intenta de nuevo.';
}

export function fieldErrors(error: unknown): Record<string, string> {
  if (error instanceof HttpErrorResponse) {
    return (error.error as Problem | null)?.errors ?? {};
  }
  return {};
}
