import { Injectable, inject, signal } from '@angular/core';

import { Api } from './api';
import { Stats } from './models';

/** Puntos y racha del usuario, compartidos por el encabezado y el panel. Se refrescan tras cada actividad. */
@Injectable({ providedIn: 'root' })
export class StatsStore {
  private readonly api = inject(Api);
  readonly stats = signal<Stats | null>(null);

  refresh(): void {
    this.api.stats().subscribe({ next: (s) => this.stats.set(s), error: () => {} });
  }

  clear(): void {
    this.stats.set(null);
  }
}
