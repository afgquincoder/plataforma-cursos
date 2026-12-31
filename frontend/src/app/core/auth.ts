import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, firstValueFrom, map, of, tap } from 'rxjs';

import { SessionUser } from './models';

/**
 * Estado de sesión. El token vive en una cookie HttpOnly que el navegador envía solo;
 * aquí solo guardamos los datos públicos del usuario en un signal.
 */
@Injectable({ providedIn: 'root' })
export class Auth {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly _user = signal<SessionUser | null>(null);
  readonly user = this._user.asReadonly();
  readonly isLoggedIn = computed(() => this._user() !== null);

  /** Se ejecuta al iniciar la app: obtiene el token CSRF y restaura la sesión si existe. */
  async init(): Promise<void> {
    await firstValueFrom(this.http.get('/api/auth/csrf').pipe(catchError(() => of(null))));
    const user = await firstValueFrom(
      this.http.get<SessionUser>('/api/auth/me').pipe(catchError(() => of(null))),
    );
    this._user.set(user);
  }

  login(email: string, password: string): Observable<SessionUser> {
    return this.http
      .post<SessionUser>('/api/auth/login', { email, password })
      .pipe(tap((u) => this._user.set(u)));
  }

  register(name: string, email: string, password: string): Observable<SessionUser> {
    return this.http
      .post<SessionUser>('/api/auth/register', { name, email, password })
      .pipe(tap((u) => this._user.set(u)));
  }

  forgotPassword(email: string): Observable<void> {
    return this.http.post<void>('/api/auth/password/forgot', { email });
  }

  /** Cambia la contraseña con el código del correo y deja la sesión iniciada. */
  resetPassword(email: string, code: string, password: string): Observable<SessionUser> {
    return this.http
      .post<SessionUser>('/api/auth/password/reset', { email, code, password })
      .pipe(tap((u) => this._user.set(u)));
  }

  logout(): void {
    this.http
      .post('/api/auth/logout', {})
      .pipe(
        map(() => null),
        catchError(() => of(null)),
      )
      .subscribe(() => {
        this._user.set(null);
        this.router.navigateByUrl('/');
      });
  }

  /** La sesión expiró en el servidor (401). */
  sessionExpired(): void {
    if (this._user()) {
      this._user.set(null);
      this.router.navigate(['/ingresar'], { queryParams: { expirada: 1 } });
    }
  }
}
