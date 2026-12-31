import { HttpClient } from '@angular/common/http';
import { DestroyRef, Injectable, inject } from '@angular/core';
import { catchError, fromEvent, merge, of } from 'rxjs';

const PING_EVERY_MS = 10 * 60_000;
/** Trabajar en el IDE con la pestaña de fondo también es estudiar, por eso el margen es amplio. */
const STUDY_WINDOW_MS = 60 * 60_000;

/**
 * Render (plan gratuito) apaga la API tras 15 minutos sin peticiones. Mientras alguien estudia, una consulta
 * mínima (no toca la base de datos) evita que se duerma a mitad de una lección.
 */
@Injectable({ providedIn: 'root' })
export class KeepAwake {
  private readonly http = inject(HttpClient);
  private readonly destroyRef = inject(DestroyRef);
  private lastUse = Date.now();
  private lastPing = Date.now();
  private started = false;

  start(): void {
    if (this.started) return;
    this.started = true;
    const uses = merge(
      ...['pointerdown', 'keydown', 'scroll', 'visibilitychange'].map((e) => fromEvent(document, e, { passive: true })),
    ).subscribe(() => {
      this.lastUse = Date.now();
      this.pingIfDue(); // al volver tras una pausa larga, el servidor empieza a despertar de una vez
    });
    const timer = setInterval(() => this.pingIfDue(), 60_000);
    this.destroyRef.onDestroy(() => {
      uses.unsubscribe();
      clearInterval(timer);
    });
  }

  private pingIfDue(): void {
    const now = Date.now();
    if (now - this.lastPing < PING_EVERY_MS || now - this.lastUse > STUDY_WINDOW_MS) return;
    this.lastPing = now;
    this.http.get('/api/auth/csrf').pipe(catchError(() => of(null))).subscribe();
  }
}
