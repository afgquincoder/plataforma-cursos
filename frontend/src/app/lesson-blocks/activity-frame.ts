import { Component, computed, input } from '@angular/core';

const LABELS: Record<string, { icon: string; label: string }> = {
  quiz: { icon: '❓', label: 'Quiz' },
  codigo: { icon: '💻', label: 'Ejercicio de código' },
  caso: { icon: '🧠', label: 'Caso abierto' },
  diagrama: { icon: '🗺️', label: 'Diagrama' },
  salida: { icon: '🖥️', label: 'Práctica en tu computador' },
  proyecto: { icon: '🚀', label: 'Hito del proyecto' },
};

/** Marco visual común de todas las actividades. */
@Component({
  selector: 'app-activity-frame',
  template: `
    <section class="card my-8 overflow-hidden" [class.ring-2]="passed()" [class.ring-green-200]="passed()">
      <header class="flex flex-wrap items-center gap-2 border-b border-slate-100 bg-slate-50 px-5 py-3">
        <span class="text-lg" aria-hidden="true">{{ meta().icon }}</span>
        <span class="text-xs font-bold uppercase tracking-wider text-slate-500">{{ meta().label }}</span>
        @if (title()) {
          <span class="font-semibold text-slate-900">· {{ title() }}</span>
        }
        <span class="ml-auto flex items-center gap-2">
          @if (passed()) {
            <span class="chip bg-green-100 text-green-700">✓ Aprobado · {{ bestScore() }}/100</span>
          } @else if (attempts() > 0) {
            <span class="chip bg-slate-200 text-slate-600">{{ attempts() }} intento(s) · mejor {{ bestScore() }}</span>
          }
          @if (points()) {
            <span class="chip bg-brand-50 text-brand-700">⭐ {{ points() }}</span>
          }
        </span>
      </header>
      <div class="p-5">
        <ng-content />
      </div>
    </section>
  `,
})
export class ActivityFrame {
  readonly type = input.required<string>();
  readonly title = input<string | undefined>();
  readonly points = input<number | null | undefined>();
  readonly passed = input(false);
  readonly attempts = input(0);
  readonly bestScore = input(0);
  protected readonly meta = computed(() => LABELS[this.type()] ?? { icon: '•', label: this.type() });
}
