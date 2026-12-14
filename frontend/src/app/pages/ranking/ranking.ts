import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';

import { Api } from '../../core/api';
import { Auth } from '../../core/auth';

@Component({
  selector: 'app-ranking',
  template: `
    <section class="mx-auto max-w-2xl px-4 py-10">
      <h1 class="text-3xl font-bold tracking-tight">Ranking</h1>
      <p class="mt-2 text-slate-600">Los puntos premian la práctica constante. Compite contigo mismo primero. 😉</p>
      <ol class="card mt-8 divide-y divide-slate-100">
        @for (row of rows() ?? []; track $index; let i = $index) {
          <li class="flex items-center gap-4 px-5 py-3" [class.bg-brand-50]="row.name === me()">
            <span class="w-8 text-center text-lg font-bold">{{ medal(i) }}</span>
            <span class="flex-1 font-medium">{{ row.name }}</span>
            <span class="font-semibold text-brand-700">⭐ {{ row.points }}</span>
          </li>
        } @empty {
          <li class="px-5 py-8 text-center text-slate-500">Todavía nadie suma puntos. ¡Sé el primero!</li>
        }
      </ol>
    </section>
  `,
})
export class Ranking {
  private readonly api = inject(Api);
  protected readonly me = () => inject(Auth).user()?.name;
  protected readonly rows = toSignal(this.api.leaderboard());

  protected medal(i: number): string {
    return ['🥇', '🥈', '🥉'][i] ?? String(i + 1);
  }
}
