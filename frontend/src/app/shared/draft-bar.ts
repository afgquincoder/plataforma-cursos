import { Component, input } from '@angular/core';

import { Draft } from '../core/draft';

/** Estado del borrador y botones para deshacer, rehacer o volver al original. */
@Component({
  selector: 'app-draft-bar',
  template: `
    @let d = draft();
    @if (d.changed() || d.canUndo() || d.canRedo()) {
      <div class="flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-slate-600">
        @if (!d.saved()) {
          <span class="text-red-600" role="alert">Tu navegador no dejó guardar el borrador: copia tu texto antes de salir.</span>
        } @else if (d.changed()) {
          <span class="text-green-700">✓ Borrador guardado</span>
        }
        <button type="button" [class]="button" [disabled]="!d.canUndo()" (click)="d.undo()">↶ Deshacer</button>
        <button type="button" [class]="button" [disabled]="!d.canRedo()" (click)="d.redo()">↷ Rehacer</button>
        @if (d.changed()) {
          <button type="button" [class]="button" (click)="d.restoreOriginal()">{{ originalLabel() }}</button>
        }
      </div>
    }
  `,
})
export class DraftBar {
  readonly draft = input.required<Draft>();
  readonly originalLabel = input('Volver al original');
  protected readonly button = 'rounded px-1.5 py-1 font-medium hover:bg-slate-100 disabled:opacity-40 disabled:hover:bg-transparent';
}
