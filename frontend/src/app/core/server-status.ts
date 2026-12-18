import { Injectable, signal } from '@angular/core';

/** Indica si el servidor está despertando (plan gratuito de Render), para mostrar un aviso amable. */
@Injectable({ providedIn: 'root' })
export class ServerStatus {
  readonly waking = signal(false);
}
