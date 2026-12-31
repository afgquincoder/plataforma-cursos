import { Component, ElementRef, signal, viewChild } from '@angular/core';

import { AssistantPanel } from './assistant-panel';

/** Botón flotante del asistente de dudas. El panel se descarga la primera vez que se abre. */
@Component({
  selector: 'app-assistant',
  imports: [AssistantPanel],
  host: { '(document:keydown.escape)': 'close()' },
  template: `
    @defer (when opened()) {
      <app-assistant-panel [open]="open()" (closed)="close()" />
    } @loading {
      <p class="card fixed bottom-22 right-4 z-40 px-4 py-3 text-sm text-slate-500" role="status">Abriendo el asistente…</p>
    }
    <button #toggle type="button" (click)="open() ? close() : show()" [attr.aria-expanded]="open()"
            [class]="open() ? 'hidden sm:grid' : 'grid'"
            [attr.aria-label]="open() ? 'Cerrar el asistente de dudas' : 'Preguntar una duda al asistente'"
            class="fixed bottom-4 right-4 z-40 h-14 w-14 place-items-center rounded-full bg-brand-600 text-white shadow-lg transition hover:bg-brand-700 focus:outline-none focus-visible:ring-2 focus-visible:ring-brand-500 focus-visible:ring-offset-2">
      <svg viewBox="0 0 24 24" class="h-7 w-7" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
        @if (open()) {
          <path d="M6 6l12 12M18 6L6 18" />
        } @else {
          <path d="M21 11.5a8.4 8.4 0 0 1-12.2 7.5L3 21l2-5.8A8.4 8.4 0 1 1 21 11.5z" />
          <path d="M10 9.5a2.2 2.2 0 1 1 3 2c-.7.3-1 .7-1 1.3M12 15.5v.01" />
        }
      </svg>
    </button>
  `,
})
export class Assistant {
  protected readonly open = signal(false);
  protected readonly opened = signal(false);
  private readonly toggle = viewChild.required<ElementRef<HTMLButtonElement>>('toggle');

  protected show(): void {
    this.opened.set(true);
    this.open.set(true);
  }

  protected close(): void {
    if (!this.open()) return;
    this.open.set(false);
    // Espera a que el botón vuelva a ser visible en el celular.
    setTimeout(() => this.toggle().nativeElement.focus());
  }
}
