import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, retry, tap, throwError, timer } from 'rxjs';

import { Auth } from './auth';
import { ServerStatus } from './server-status';
import { EvaluationError } from './api';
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

/** Estados que indican que el servidor (Render gratuito) está dormido, despertando o reiniciándose. */
const WAKING_STATUSES = new Set([0, 502, 503, 504]);
const RETRY_DELAYS_MS = [2000, 4000, 8000, 15000, 20000, 20000];

/**
 * Reintenta automáticamente las consultas (GET) mientras el servidor despierta, y avisa a la interfaz.
 * Las escrituras (POST) no se reintentan solas para no duplicar acciones; las evaluaciones con IA
 * ya responden rápido porque corren en segundo plano.
 */
export const wakeUpRetryInterceptor: HttpInterceptorFn = (req, next) => {
  const status = inject(ServerStatus);
  if (req.method !== 'GET') {
    return next(req);
  }
  return next(req).pipe(
    retry({
      count: RETRY_DELAYS_MS.length,
      delay: (error: HttpErrorResponse, attempt) => {
        if (!WAKING_STATUSES.has(error.status)) {
          return throwError(() => error);
        }
        status.waking.set(true);
        return timer(RETRY_DELAYS_MS[attempt - 1]);
      },
    }),
    tap({ next: () => status.waking.set(false), error: () => status.waking.set(false) }),
  );
};

/** Convierte cualquier error HTTP en un mensaje entendible en español. */
export function errorMessage(error: unknown): string {
  if (error instanceof Error && error.name === 'TimeoutError') {
    return 'La evaluación tardó demasiado. Tu respuesta no se perdió: intenta de nuevo en un momento.';
  }
  if (error instanceof EvaluationError) {
    return error.message;
  }
  if (error instanceof HttpErrorResponse) {
    const problem = error.error as Problem | null;
    if (problem?.detail) {
      return problem.detail;
    }
    if (error.status === 0 || error.status === 502 || error.status === 503 || error.status === 504) {
      return 'El servidor no respondió a tiempo. Si estuvo inactivo, puede tardar hasta un minuto en despertar: intenta de nuevo.';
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
