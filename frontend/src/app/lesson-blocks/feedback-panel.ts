import { Component, input } from '@angular/core';

import { ActivityResult } from '../core/models';

@Component({
  selector: 'app-feedback-panel',
  template: `
    @let r = result();
    <div class="mt-4 rounded-xl border p-4" role="status"
         [class]="r.passed ? 'border-green-200 bg-green-50' : 'border-amber-200 bg-amber-50'">
      <div class="flex flex-wrap items-center gap-3">
        <span class="text-2xl font-extrabold" [class]="r.passed ? 'text-green-700' : 'text-amber-700'">{{ r.score }}/100</span>
        <span class="chip" [class]="r.passed ? 'bg-green-600 text-white' : 'bg-amber-500 text-white'">
          {{ r.passed ? '¡Aprobado!' : 'Aún no: necesitas 70' }}
        </span>
        @if (r.pointsEarned > 0) {
          <span class="chip bg-brand-600 text-white">+{{ r.pointsEarned }} puntos</span>
        }
      </div>
      @if (r.summary) {
        <p class="mt-3 text-sm text-slate-800">{{ r.summary }}</p>
      }
      @if (r.strengths.length) {
        <h4 class="mt-3 text-sm font-semibold text-green-800">Lo que hiciste bien</h4>
        <ul class="mt-1 list-inside list-disc space-y-1 text-sm text-slate-700">
          @for (s of r.strengths; track $index) { <li>{{ s }}</li> }
        </ul>
      }
      @if (r.improvements.length) {
        <h4 class="mt-3 text-sm font-semibold text-amber-800">Para mejorar</h4>
        <ul class="mt-1 list-inside list-disc space-y-1 text-sm text-slate-700">
          @for (s of r.improvements; track $index) { <li>{{ s }}</li> }
        </ul>
      }
      @if (r.nextStep) {
        <p class="mt-3 text-sm text-slate-700"><span class="font-semibold">Siguiente paso:</span> {{ r.nextStep }}</p>
      }
    </div>
  `,
})
export class FeedbackPanel {
  readonly result = input.required<ActivityResult>();
}
